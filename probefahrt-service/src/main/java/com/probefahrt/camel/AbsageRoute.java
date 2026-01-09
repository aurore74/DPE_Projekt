package com.probefahrt.camel;

import org.apache.camel.builder.RouteBuilder;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Verantwortlich: Ursule Kouekem
 * Aufgabe: Verarbeitung von Absage-Nachrichten aus JMS
 */
@ApplicationScoped
public class AbsageRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("activemq:queue:probefahrt.absage")
            .routeId("absage-route")
            .log("Absage erhalten: ${body}")

            // Beispiel: Content-Based Routing
            .choice()
                .when(body().contains("Premium"))
                    .log("Premium-Absage")
                    .to("file:outbox/premium")
                .otherwise()
                    .log("Standard-Absage")
                    .to("file:outbox/standard")
            .end();

    }
  

}
