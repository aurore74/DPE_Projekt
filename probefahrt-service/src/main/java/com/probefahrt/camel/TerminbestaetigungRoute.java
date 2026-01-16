package com.probefahrt.camel;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

import java.util.Map;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * - Empfang der Terminbestätigung aus JMS (asynchron)
 * - Transformation JSON -> XML (bidirektional zu TerminanfrageRoute XML->JSON)
 * - Persistenz im Dateisystem (zweites System)
 * - Weiterleitung an CIB Seven / Camunda per Message Correlation
 *   (Prozess wartet an Message Intermediate Catch Event "Terminbestaetigt")
 */
@ApplicationScoped
public class TerminbestaetigungRoute extends RouteBuilder {

    @Override
    public void configure() {

        // Robust: falls Camunda down/400 etc. -> Route soll nicht Quarkus killen
        onException(Exception.class)
            .log("FEHLER in TerminbestaetigungRoute: ${exception.class} - ${exception.message}")
            .handled(true);

        from("activemq:queue:terminbestaetigung.queue")
            .routeId("terminbestaetigung-route")
            .log("Terminbestätigung empfangen (JSON): ${body}")

            // 1) JSON -> Map
            .unmarshal().json()

            // 2) requestId als Header
            .process(ex -> {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = ex.getIn().getBody(Map.class);

                String requestId = map == null ? null : String.valueOf(map.get("requestId"));
                if (requestId == null || requestId.isBlank()) requestId = "UNKNOWN";

                ex.getIn().setHeader("requestId", requestId);
            })

            // 3) Map -> XML String (Transformation)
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

            // 4) Persistenz: File
            .to("file:outbox/terminbestaetigung?fileName=terminbestaetigung-${date:now:yyyyMMddHHmmss}-${header.requestId}.xml")
            .log("Terminbestätigung als XML gespeichert für requestId=${header.requestId}")

            // 5) Camunda Message Correlation (BPMN Message Name: Terminbestaetigt)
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

            // CIB Seven / Camunda REST
            .to("http://localhost:8080/engine-rest/message")
            .log("Camunda korreliert: Terminbestaetigt für requestId=${header.requestId}");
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
