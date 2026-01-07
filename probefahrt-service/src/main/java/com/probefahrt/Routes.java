package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@ApplicationScoped
public class Routes extends RouteBuilder {

  private static final Pattern TYPE_PATTERN = Pattern.compile("type='([^']+)'");

  @Override
  public void configure() {

    // 1) generate eien Nachricht jede 10 sek -> JMS
    from("timer:gen?period=10s")
        .routeId("generator")
        .setBody().simple(
            "<appointment type='AppointmentProposed' id='A${date:now:HHmmss}' requestId='R42' vehicle='Golf-7' slot='2026-01-20T10:00Z'/>"
        )
        .to("activemq:queue:probefahrt.events");

    // 2) Liest JMS -> CBR + schreibt XML +schreibtJSON
    from("activemq:queue:probefahrt.events")
        .routeId("fromJms")
        .to("log:probefahrt.events?level=INFO")

        // extraire eventType depuis le XML (type='...')
        .process(exchange -> {
          String body = exchange.getIn().getBody(String.class);
          String type = "UNKNOWN";
          if (body != null) {
            Matcher m = TYPE_PATTERN.matcher(body);
            if (m.find()) type = m.group(1);
          }
          exchange.getIn().setHeader("eventType", type);
        })

        // Content-Based Routing: man schreibt  in mehrerer ordern
        .choice()
          .when(header("eventType").isEqualTo("AppointmentProposed"))
            .toD("file:outbox/proposed?fileName=${date:now:yyyyMMdd-HHmmssSSS}-${header.eventType}.xml")
          .when(header("eventType").isEqualTo("AppointmentConfirmed"))
            .toD("file:outbox/confirmed?fileName=${date:now:yyyyMMdd-HHmmssSSS}-${header.eventType}.xml")
          .when(header("eventType").isEqualTo("AppointmentRejected"))
            .toD("file:outbox/rejected?fileName=${date:now:yyyyMMdd-HHmmssSSS}-${header.eventType}.xml")
          .otherwise()
            .toD("file:outbox/other?fileName=${date:now:yyyyMMdd-HHmmssSSS}-${header.eventType}.xml")
        .end()

        // einfache Transformation  XML -> JSON 
        .setBody(exchange -> {
          String type = exchange.getIn().getHeader("eventType", String.class);
          String xml = exchange.getIn().getBody(String.class);
          return "{"
              + "\"eventType\":\"" + (type == null ? "" : type) + "\","
              + "\"payloadXml\":" + toJsonString(xml)
              + "}";
        })
        .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
        .toD("file:outbox-json?fileName=${date:now:yyyyMMdd-HHmmssSSS}-${header.eventType}.json");
  }

  private static String toJsonString(String s) {
    if (s == null) return "null";
    String escaped = s
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\r", "\\r")
        .replace("\n", "\\n");
    return "\"" + escaped + "\"";
  }
}
