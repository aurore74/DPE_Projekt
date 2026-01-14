package com.probefahrt.camel;

import org.apache.camel.builder.RouteBuilder;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * - Empfang der Terminbestätigung aus JMS
 * - Routing / Logging
 */
@ApplicationScoped
public class TerminbestaetigungRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("activemq:queue:terminbestaetigung.queue")
            .routeId("terminbestaetigung-route")
            .log("Terminbestätigung empfangen: ${body}")
            .to("file:outbox/terminbestaetigung?fileName=terminbestaetigung-${date:now:yyyyMMddHHmmss}.xml");
    }
}
