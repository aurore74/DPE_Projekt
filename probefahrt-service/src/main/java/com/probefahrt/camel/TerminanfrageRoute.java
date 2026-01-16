package com.probefahrt.camel;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class TerminanfrageRoute extends RouteBuilder {

    /**
     * Verantwortlich: Ursule Kouekem
     *
     * Zweck:
     * - Liest Terminanfragen (XML) aus ActiveMQ
     * - Speichert das Event in der DB (zweites System)
     * - Content-Based Routing: je nach Fahrzeug -> JSON oder XML
     * - Persistiert zusätzlich Dateien in der Outbox (Dateisystem)
     */

    // Regex akzeptiert sowohl ' als auch " (damit es bei beiden XML-Varianten funktioniert)
    private static final Pattern TYPE_PATTERN = Pattern.compile("type=['\"]([^'\"]+)['\"]");
    private static final Pattern REQ_PATTERN  = Pattern.compile("requestId=['\"]([^'\"]+)['\"]");
    private static final Pattern VEH_PATTERN  = Pattern.compile("vehicle=['\"]([^'\"]+)['\"]");
    private static final Pattern SLOT_PATTERN = Pattern.compile("slot=['\"]([^'\"]+)['\"]");

    @Override
    public void configure() {

        from("{{probefahrt.queue.terminanfrage}}")
            .routeId("terminanfrage-route")
            .log("Terminanfrage empfangen (XML): ${body}")
            .convertBodyTo(String.class)

            // Original-XML sichern (wird später für File/Transformation wieder gebraucht)
            .setHeader("rawXml", body())

            // Felder aus dem XML extrahieren (für das Projekt ausreichend)
            .process(exchange -> {
                String xml = exchange.getIn().getHeader("rawXml", String.class);

                exchange.getIn().setHeader("eventType", extract(xml, TYPE_PATTERN, "UNKNOWN"));
                exchange.getIn().setHeader("requestId", extract(xml, REQ_PATTERN, "UNKNOWN"));
                exchange.getIn().setHeader("vehicle",   extract(xml, VEH_PATTERN, ""));
                exchange.getIn().setHeader("slot",      extract(xml, SLOT_PATTERN, ""));
            })

            // Persistenz #1: DB (zweites System)
            // Hinweis: Für ein Uni-Projekt ok. In echten Projekten besser PreparedStatements nutzen.
            .process(exchange -> {
                String requestId = exchange.getIn().getHeader("requestId", String.class);
                String vehicle   = exchange.getIn().getHeader("vehicle", String.class);
                String eventType = exchange.getIn().getHeader("eventType", String.class);
                String xml       = exchange.getIn().getHeader("rawXml", String.class);

                // Minimales Escaping, damit einzelne Quotes im XML nicht das SQL kaputt machen
                String safeXml = (xml == null) ? "" : xml.replace("'", "''");

                String sql = "INSERT INTO termin_events(request_id, event_type, vehicle, payload_xml) VALUES ("
                        + "'" + nullToEmpty(requestId) + "',"
                        + "'" + nullToEmpty(eventType) + "',"
                        + "'" + nullToEmpty(vehicle) + "',"
                        + "'" + safeXml + "'"
                        + ")";

                exchange.getIn().setBody(sql);
            })
            .to("jdbc:default")

            // Body wieder auf XML setzen (für CBR + File/Transformation)
            .setBody(header("rawXml"))

            // Content-Based Routing + Persistenz #2: File
            // Wichtig: Vergleich über simple(), damit {{...}} zuverlässig aufgelöst wird
            .choice()
                .when(simple("${header.vehicle?.trim()} == '{{probefahrt.cbr.vehicleJson}}'"))
                    .log("Routing nach JSON-System (vehicle=${header.vehicle})")

                    // Transformation XML -> JSON (Map -> JSON)
                    .process(exchange -> {
                        String xml = exchange.getIn().getBody(String.class);

                        Map<String, Object> json = new HashMap<>();
                        json.put("eventType", exchange.getIn().getHeader("eventType"));
                        json.put("requestId", exchange.getIn().getHeader("requestId"));
                        json.put("vehicle", exchange.getIn().getHeader("vehicle"));
                        json.put("slot", exchange.getIn().getHeader("slot"));
                        json.put("payloadXml", xml);

                        exchange.getIn().setBody(json);
                    })
                    .marshal().json()
                    .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                    .toD("file:{{probefahrt.outbox.dir}}/terminanfrage/json"
                            + "?fileName=terminanfrage-${date:now:yyyyMMddHHmmss}-${header.requestId}.json")

                .otherwise()
                    .log("Routing nach XML-System (vehicle=${header.vehicle})")
                    .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                    .toD("file:{{probefahrt.outbox.dir}}/terminanfrage/xml"
                            + "?fileName=terminanfrage-${date:now:yyyyMMddHHmmss}-${header.requestId}.xml")
            .end();
    }

    private static String extract(String xml, Pattern p, String def) {
        if (xml == null) return def;
        Matcher m = p.matcher(xml);
        return m.find() ? m.group(1).trim() : def;
    }

    private static String nullToEmpty(String s) {
        return (s == null) ? "" : s;
    }
}
