package com.probefahrt.worker;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.client.*;

import java.util.Map;

@Path("/worker/feedback-anfordern")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class FeedbackAnfordernWorker {

    private static final String CAMUNDA_URL =
        "http://localhost:8080/engine-rest/external-task";

    @POST
    public Response execute() {

        Client client = ClientBuilder.newClient();

        // fetch & lock
        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 1,
          "topics": [
            {
              "topicName": "feedback-anfordern",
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
            return Response.ok("Kein Feedback-Task gefunden").build();
        }

        String taskId = (String) tasks[0].get("id");

        //complete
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
            "External Task 'Feedback anfordern' abgeschlossen"
        ).build();
    }
}
