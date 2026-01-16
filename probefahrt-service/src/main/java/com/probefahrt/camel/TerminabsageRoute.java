package com.probefahrt.camel;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.builder.RouteBuilder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class TerminabsageRoute extends RouteBuilder {

    private static final Pattern REQ_PATTERN = Pattern.compile("requestId='([^']+)'");
    private static final Pattern VEH_PATTERN = Pattern.compile("vehicle='([^']+)'");

    @Override
    public void configure() {

        from("activemq:queue:terminabsage.queue")
            .routeId("terminabsage-route")
            .convertBodyTo(String.class)
            .log("Terminabsage empfangen (XML): ${body}")

            // requestId/vehicle extrahieren
            .process(exchange -> {
                String xml = exchange.getIn().getBody(String.class);
                exchange.getIn().setHeader("requestId", extract(xml, REQ_PATTERN, "UNKNOWN"));
                exchange.getIn().setHeader("vehicle", extract(xml, VEH_PATTERN, ""));
                exchange.getIn().setHeader("eventType", "Terminabsage");
            })

            // 1) Persistenz: Datei
            .toD("file:outbox/terminabsage?fileName=terminabsage-${date:now:yyyyMMddHHmmss}-${header.requestId}.xml")

            // 2) Persistenz: DB (mehrere Systeme)
            .setBody(exchange -> {
                String requestId = exchange.getIn().getHeader("requestId", String.class);
                String vehicle = exchange.getIn().getHeader("vehicle", String.class);
                String xml = exchange.getIn().getBody(String.class);

                // Achtung: Einfaches Escaping für SQL
                String safeXml = xml == null ? "" : xml.replace("'", "''");

                return "INSERT INTO termin_events(request_id, event_type, vehicle, payload_xml) VALUES ("
                        + "'" + (requestId == null ? "" : requestId) + "',"
                        + "'Terminabsage',"
                        + "'" + (vehicle == null ? "" : vehicle) + "',"
                        + "'" + safeXml + "'"
                        + ")";
            })
            .to("jdbc:default")

        ;
    }

    private static String extract(String xml, Pattern p, String def) {
        if (xml == null) return def;
        Matcher m = p.matcher(xml);
        return m.find() ? m.group(1) : def;
    }
}
