package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.client.*;

import java.util.Map;

/**
 * Responsibility: Ursule Kouekem
 * Aufgabe: External Task Worker für "Terminbestaetigung senden"
 */
@Path("/worker/terminbestaetigung-senden")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class TerminbestaetigungSendenWorker {

    private static final String CAMUNDA_URL =
        "http://localhost:8080/engine-rest/external-task";

    @POST
    public Response execute() {

        Client client = ClientBuilder.newClient();

        // Fetch & Lock
        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 1,
          "topics": [
            {
              "topicName": "terminbestaetigung-senden",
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
            return Response.ok(
                "Keine External Task 'terminbestaetigung-senden' gefunden"
            ).build();
        }

        String taskId = (String) tasks[0].get("id");

        // Complete Task
        client
            .target(CAMUNDA_URL + "/" + taskId + "/complete")
            .request()
            .post(Entity.json("""
            {
              "workerId": "probefahrt-worker"
            }
            """));

        return Response.ok(
            "External Task 'terminbestaetigung-senden' abgeschlossen"
        ).build();
    }
}
