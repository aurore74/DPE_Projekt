package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.client.*;

import java.util.Map;

@Path("/worker/alternative-fahrzeuge-pruefen")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class AlternativeFahrzeugePruefenWorker {

    private static final String CAMUNDA_URL =
        "http://localhost:8080/engine-rest/external-task";

    @POST
    public Response execute(@QueryParam("alternative") Boolean alternative) {

        boolean alternativeGefunden =
            (alternative != null) ? alternative : false;

        Client client = ClientBuilder.newClient();

        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 1,
          "topics": [
            {
              "topicName": "alternative-fahrzeuge-pruefen",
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
            "alternativeGefunden": {
              "value": %s,
              "type": "Boolean"
            }
          }
        }
        """.formatted(alternativeGefunden);

        client
            .target(CAMUNDA_URL + "/" + taskId + "/complete")
            .request()
            .post(Entity.json(completeBody));

        return Response.ok(
            "Alternative Fahrzeuge geprüft (alternativeGefunden="
            + alternativeGefunden + ")"
        ).build();
    }
}
