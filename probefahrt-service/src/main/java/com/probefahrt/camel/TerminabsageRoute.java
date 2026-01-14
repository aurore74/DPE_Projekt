package com.probefahrt.camel;

import org.apache.camel.builder.RouteBuilder;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * - Empfang der Terminabsage aus JMS
 * - Routing / Logging
 */
@ApplicationScoped
public class TerminabsageRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("activemq:queue:terminabsage.queue")
            .routeId("terminabsage-route")
            .log("Terminabsage empfangen: ${body}")
            .to("file:outbox/terminabsage?fileName=terminabsage-${date:now:yyyyMMddHHmmss}.xml");
    }
}
