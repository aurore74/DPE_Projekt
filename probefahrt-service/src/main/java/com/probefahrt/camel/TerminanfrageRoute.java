package com.probefahrt.camel;

import org.apache.camel.builder.RouteBuilder;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * - Empfang der Terminanfrage aus JMS
 * - Routing / Logging (Integrationsschicht)
 */
@ApplicationScoped
public class TerminanfrageRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("activemq:queue:terminanfrage.queue")
            .routeId("terminanfrage-route")
            .log("Terminanfrage empfangen: ${body}")
            .to("file:outbox/terminanfrage?fileName=terminanfrage-${date:now:yyyyMMddHHmmss}.xml");
    }
}
