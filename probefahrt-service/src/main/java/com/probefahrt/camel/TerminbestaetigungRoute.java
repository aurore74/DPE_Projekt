package com.probefahrt.camel;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

import java.util.Map;

@ApplicationScoped
public class TerminbestaetigungRoute extends RouteBuilder {

    /**
     * Verantwortlich: Ursule Kouekem
     *
     * Zweck:
     * - Liest Terminbestätigungen (JSON) aus ActiveMQ
     * - Transformiert JSON -> XML
     * - Speichert XML in der Outbox
     * - Korreliert die Message zurück an Camunda (engine-rest/message)
     */

    @Override
    public void configure() {

        // Fehler abfangen, damit Quarkus nicht komplett stoppt
        onException(Exception.class)
            .log("FEHLER TerminbestaetigungRoute: ${exception.message}")
            .handled(true);

        from("{{probefahrt.queue.terminbestaetigung}}")
            .routeId("terminbestaetigung-route")
            .log("Terminbestätigung empfangen (JSON): ${body}")

            // JSON -> Map
            .unmarshal().json()

            // requestId als Header (für Dateiname + Correlation)
            .process(ex -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = ex.getIn().getBody(Map.class);

                String requestId = map == null ? null : String.valueOf(map.get("requestId"));
                if (requestId == null || requestId.isBlank()) requestId = "UNKNOWN";

                ex.getIn().setHeader("requestId", requestId);
            })

            // Transformation: Map -> XML
            .process(ex -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = ex.getIn().getBody(Map.class);

                String requestId = String.valueOf(map.getOrDefault("requestId", ""));
                String vehicle   = String.valueOf(map.getOrDefault("vehicle", ""));
                String slot      = String.valueOf(map.getOrDefault("slot", ""));
                String status    = String.valueOf(map.getOrDefault("status", "confirmed"));

                String xml = "<terminbestaetigung>"
                        + "<requestId>" + escapeXml(requestId) + "</requestId>"
                        + "<vehicle>" + escapeXml(vehicle) + "</vehicle>"
                        + "<slot>" + escapeXml(slot) + "</slot>"
                        + "<status>" + escapeXml(status) + "</status>"
                        + "</terminbestaetigung>";

                ex.getIn().setBody(xml);
            })

            // Persistenz: Datei schreiben
            .toD("file:{{probefahrt.outbox.dir}}/terminbestaetigung"
                + "?fileName=terminbestaetigung-${date:now:yyyyMMddHHmmss}-${header.requestId}.xml")
            .log("XML gespeichert (requestId=${header.requestId})")

            // Camunda Message Correlation
            .process(ex -> {
                String requestId = ex.getIn().getHeader("requestId", String.class);
                if (requestId == null || requestId.isBlank()) requestId = "UNKNOWN";

                String camundaJson = """
                {
                  "messageName": "Terminbestaetigt",
                  "businessKey": "%s"
                }
                """.formatted(requestId);

                ex.getIn().setBody(camundaJson);
            })
            .setHeader(Exchange.HTTP_METHOD, constant("POST"))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))

            // CIB Seven / Camunda REST (konfigurierbar)
            .toD("{{camunda.base-url}}/message?throwExceptionOnFailure=false")
            .log("Camunda Correlation versucht: requestId=${header.requestId}, http=${header.CamelHttpResponseCode}");
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
