package com.probefahrt;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class Routes extends RouteBuilder {
  @Override
  public void configure() {

    from("activemq:queue:probefahrt.events")
        .routeId("fromBpmn")
        .to("log:probefahrt.events?level=INFO")
        .to("file:outbox?fileName=${date:now:yyyyMMdd-HHmmssSSS}.xml");

    from("timer:gen?period=10s")
        .setBody().simple("<appointment type='AppointmentProposed' id='A${date:now:HHmmss}' requestId='R42' vehicle='Golf-7' slot='2025-12-12T10:00Z'/>")
        .to("activemq:queue:probefahrt.events");
  }
}
