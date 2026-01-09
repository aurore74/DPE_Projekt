package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class CamundaClient {

    private static final String CAMUNDA_URL =
            "http://localhost:8080/engine-rest/message";

    /**
     * Startet einen Prozess über ein Message-Start-Event
     * Message-Name: Probefahrt-Anfrage
     */
    public String startByMessage(String requestId,
                                 Boolean fahrzeugVerfuegbar,
                                 Boolean alternativeGefunden) {

        String payload = """
        {
          "messageName": "Probefahrt-Anfrage",
          "businessKey": "%s",
          "processVariables": {
            "fahrzeugVerfuegbar": { "value": %s, "type": "Boolean" },
            "alternativeGefunden": { "value": %s, "type": "Boolean" }
          }
        }
        """.formatted(
                requestId,
                fahrzeugVerfuegbar,
                alternativeGefunden
        );

        return sendMessage(payload);
    }

    /**
     * Korreliert eine Message über Business Key
     */
    public String correlateMessage(String messageName, String businessKey) {

    String payload = """
    {
      "messageName": "%s",
      "businessKey": "%s"
    }
    """.formatted(messageName, businessKey);

    return sendMessage(payload);
}


    /**
     * Gemeinsame REST-Kommunikation mit Camunda
     */
    private String sendMessage(String json) {

        Client client = ClientBuilder.newClient();

        Response response = client
                .target(CAMUNDA_URL)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(json));

        return "Camunda Antwort: HTTP " + response.getStatus();
    }
}
