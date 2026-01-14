package com.probefahrt.worker;

import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;

import java.util.Map;

/**
 * Responsibility: Ursule Kouekem
 * Aufgabe: External Task Worker für "Anfrage validieren"
 */
@Path("/worker/anfrage-validieren")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AnfrageValidierenWorker {

    private static final String CAMUNDA_URL =
        "http://localhost:8080/engine-rest/external-task";

    @POST
    public Response execute(@QueryParam("available") Boolean available) {

        boolean fahrzeugVerfuegbar = (available != null) ? available : true;

        Client client = ClientBuilder.newClient();

        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 1,
          "usePriority": true,
          "topics": [
            {
              "topicName": "anfrage-validieren",
              "lockDuration": 10000
            }
          ]
        }
        """;

        Map<String, Object>[] tasks = client
            .target(CAMUNDA_URL + "/fetchAndLock")
            .request()
            .post(Entity.json(fetchBody), Map[].class);

        if (tasks == null || tasks.length == 0) {
            return Response.ok("Keine External Task gefunden").build();
        }

        String taskId = (String) tasks[0].get("id");

        String completeBody = """
        {
          "workerId": "probefahrt-worker",
          "variables": {
            "fahrzeugVerfuegbar": {
              "value": %s,
              "type": "Boolean"
            }
          }
        }
        """.formatted(fahrzeugVerfuegbar);

        client
            .target(CAMUNDA_URL + "/" + taskId + "/complete")
            .request()
            .post(Entity.json(completeBody));

        return Response.ok(
            "External Task 'Anfrage validieren' abgeschlossen (fahrzeugVerfuegbar="
            + fahrzeugVerfuegbar + ")"
        ).build();
    }
}
