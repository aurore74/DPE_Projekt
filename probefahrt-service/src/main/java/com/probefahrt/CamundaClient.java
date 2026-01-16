package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * Zweck:
 * - Kapselt REST-Aufrufe an Camunda/CIB seven
 * - Start per Message-Start-Event
 * - Correlation per Message + businessKey
 */
@ApplicationScoped
public class CamundaClient {

    @ConfigProperty(name = "camunda.base-url")
    String camundaBaseUrl; // z.B. http://localhost:8080/engine-rest

    @ConfigProperty(name = "camunda.message.start")
    String startMessageName; // z.B. Probefahrt-Anfrage

    public String startByMessage(String requestId,
                                 Boolean fahrzeugVerfuegbar,
                                 Boolean alternativeGefunden) {

        MessageRequest req = new MessageRequest(
                startMessageName,
                requestId,
                fahrzeugVerfuegbar,
                alternativeGefunden
        );

        return sendMessage(req);
    }

    public String correlateMessage(String messageName, String businessKey) {
        MessageRequest req = new MessageRequest(messageName, businessKey);
        return sendMessage(req);
    }

    private String sendMessage(MessageRequest request) {

        String url = camundaBaseUrl + "/message";

        Client client = ClientBuilder.newClient();
        Response response = null;

        try {
            response = client
                    .target(url)
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.entity(request, MediaType.APPLICATION_JSON));

            return "Camunda Antwort: HTTP " + response.getStatus();

        } finally {
            if (response != null) {
                response.close();
            }
            client.close();
        }
    }
}
