// Autor: Lorenz Schreyer (los5649)
// Art und Weise (Trial And Error) durch KI und Internet

package com.schreyer.camel;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import java.util.HashMap;
import java.util.Map;


public class BehoerdeRoute extends RouteBuilder {
    @Override
    public void configure() {

        from("jms:queue:behoerde_in").routeId("behoerde_in")
            .log("Nachricht erhalten: ${body}")
            .convertBodyTo(String.class)
            .choice()
                .when(jsonpath("$.evb_nummer"))
                    .log("Behördliche Anmeldung eingeleitet")
                    .to("jms:queue:behoerde_anmeldung")
                .otherwise()
                    .log("Behördliche Abmeldung eingeleitet")
                    .process((exchange) -> {
                        Object body = exchange.getIn().getBody();
                        Map<String, Object> map = (Map<String, Object>) body;
                        map.put("abgearbeitet", "true");
                        exchange.getIn().setBody(map);
                    })
                    .to("jms:queue:behoerde_abmeldung")
                .end();

        from("jms:queue:behoerde_anmeldung").routeId("behoerde_anmeldung")
            .onException(HttpOperationFailedException.class)
                .log("Fehler bei der behördlichen Anmeldung: ${exception.message}")
                .handled(true)
            .end()
            .log("Antwort von Behörde bekommen zur Anmeldung: ${body}")
            .process((exchange) -> {
                Map<String, Object> map = new HashMap<>();
                map.put("messageName", "Message_fahrzeug_angemeldet");
                map.put("businessKey", exchange.getIn().getHeader("businessKey"));
                exchange.getIn().setBody(map);
            })
            .marshal().json()
            .setHeader(Exchange.HTTP_METHOD, constant("POST"))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .to("http://cibseven:8080/engine-rest/message");

        from("jms:queue:behoerde_abmeldung").routeId("behoerde_abmeldung")
            .onException(HttpOperationFailedException.class)
                .log("Fehler bei der behördlichen Abmeldung: ${exception.message}")
                .handled(true)
            .end()
            .log("Antwort von Behörde bekommen zur Abmeldung: ${body}")
            .process((exchange) -> {
                String xmlString = """
                    <messageName>
                        Message_fahrzeug_abgemeldet
                    </messageName>
                    <businessKey>
                        %s
                    </businessKey>
                """.formatted(exchange.getIn().getHeader("businessKey"));
                XmlMapper xmlMapper = new XmlMapper();
                Map<String, String> map = xmlMapper.readValue(xmlString, Map.class);
                exchange.getIn().setBody(map);
            })
            .marshal().json()
            .setHeader(Exchange.HTTP_METHOD, constant("POST"))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .to("http://cibseven:8080/engine-rest/message");
    }
}
