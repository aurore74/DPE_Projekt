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

    private static final Pattern TYPE_PATTERN = Pattern.compile("type='([^']+)'");
    private static final Pattern REQ_PATTERN  = Pattern.compile("requestId='([^']+)'");
    private static final Pattern VEH_PATTERN  = Pattern.compile("vehicle='([^']+)'");
    private static final Pattern SLOT_PATTERN = Pattern.compile("slot='([^']+)'");

    @Override
    public void configure() {

        from("activemq:queue:terminanfrage.queue")
            .routeId("terminanfrage-route")
            .log("Terminanfrage empfangen (XML): ${body}")
            .convertBodyTo(String.class)

            // Original-XML sichern (damit wir nach DB-Insert noch damit arbeiten können)
            .setHeader("rawXml", body())

            // Felder extrahieren
            .process(exchange -> {
                String xml = exchange.getIn().getHeader("rawXml", String.class);

                exchange.getIn().setHeader("eventType", extract(xml, TYPE_PATTERN, "UNKNOWN"));
                exchange.getIn().setHeader("requestId", extract(xml, REQ_PATTERN, "UNKNOWN"));
                exchange.getIn().setHeader("vehicle",   extract(xml, VEH_PATTERN, ""));
                exchange.getIn().setHeader("slot",      extract(xml, SLOT_PATTERN, ""));
            })

            // Persistenz #1: DB (zweites System)
            .process(exchange -> {
                String requestId = exchange.getIn().getHeader("requestId", String.class);
                String vehicle   = exchange.getIn().getHeader("vehicle", String.class);
                String eventType = exchange.getIn().getHeader("eventType", String.class);
                String xml       = exchange.getIn().getHeader("rawXml", String.class);

                String safeXml = xml == null ? "" : xml.replace("'", "''");

                String sql = "INSERT INTO termin_events(request_id, event_type, vehicle, payload_xml) VALUES ("
                        + "'" + (requestId == null ? "" : requestId) + "',"
                        + "'" + (eventType == null ? "" : eventType) + "',"
                        + "'" + (vehicle == null ? "" : vehicle) + "',"
                        + "'" + safeXml + "'"
                        + ")";

                exchange.getIn().setBody(sql);
            })
            .to("jdbc:default")

            // Body wieder auf XML setzen (für File/Transform)
            .setBody(header("rawXml"))

            // Content-Based Routing + Persistenz #2: File
            .choice()
                .when(header("vehicle").isEqualTo("Golf-7"))
                    .log("Routing nach JSON-System (Golf-7)")

                    // XML -> JSON (Map -> JSON) = echte Transformation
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
                    .toD("file:outbox/terminanfrage/json?fileName=terminanfrage-${date:now:yyyyMMddHHmmss}-${header.requestId}.json")
                .otherwise()
                    .log("Routing nach XML-System (anderes Fahrzeug)")
                    .setHeader(Exchange.CONTENT_TYPE, constant("application/xml"))
                    .toD("file:outbox/terminanfrage/xml?fileName=terminanfrage-${date:now:yyyyMMddHHmmss}-${header.requestId}.xml")
            .end();
    }

    private static String extract(String xml, Pattern p, String def) {
        if (xml == null) return def;
        Matcher m = p.matcher(xml);
        return m.find() ? m.group(1) : def;
    }
}
