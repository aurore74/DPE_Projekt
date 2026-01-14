package com.probefahrt.worker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;

import java.util.Map;

/**
 * External Task Worker für "Terminabsage senden"
 */
@ApplicationScoped
@Path("/worker/terminabsage-senden")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class TerminAbsageSendenWorker {

    private static final String CAMUNDA_URL =
            "http://localhost:8080/engine-rest/external-task";

    @POST
    public Response execute() {

        Client client = ClientBuilder.newClient();

        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 1,
          "usePriority": true,
          "topics": [
            {
              "topicName": "terminabsage-senden",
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
            return Response.ok("Keine External Task 'terminabsage-senden' gefunden").build();
        }

        String taskId = (String) tasks[0].get("id");

        String completeBody = """
        {
          "workerId": "probefahrt-worker"
        }
        """;

        client
                .target(CAMUNDA_URL + "/" + taskId + "/complete")
                .request()
                .post(Entity.json(completeBody));

        return Response.ok(
                "External Task 'terminabsage-senden' erfolgreich abgeschlossen"
        ).build();
    }
}
