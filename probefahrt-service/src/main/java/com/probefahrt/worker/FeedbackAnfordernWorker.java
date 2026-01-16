package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * External Task Worker (Topic: feedback-anfordern)
 * - Holt mehrere External Tasks (fetchAndLock)
 * - Wählt die Task mit passendem businessKey
 * - Schließt genau diese Task ab (complete)
 */
@Path("/worker/feedback-anfordern")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class FeedbackAnfordernWorker {

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String camundaUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDuration;

    @ConfigProperty(name = "probefahrt.worker.maxTasks")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.feedback")
    String topic;

    @POST
    @Path("/{businessKey}")
    public Response execute(@PathParam("businessKey") String businessKey) {

        Client client = ClientBuilder.newClient();
        try {
            String fetchBody = """
            {
              "workerId": "%s",
              "maxTasks": %d,
              "usePriority": true,
              "topics": [
                { "topicName": "%s", "lockDuration": %d }
              ]
            }
            """.formatted(workerId, maxTasks, topic, lockDuration);

            Map<String, Object>[] tasks = client
                .target(camundaUrl + "/fetchAndLock")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(fetchBody), Map[].class);

            if (tasks == null || tasks.length == 0) {
                return Response.ok("Keine External Task gefunden (topic=" + topic + ")").build();
            }

            Map<String, Object> chosen = null;
            for (Map<String, Object> t : tasks) {
                Object bk = t.get("businessKey");
                if (bk != null && businessKey.equals(bk.toString())) {
                    chosen = t;
                    break;
                }
            }

            if (chosen == null) {
                return Response.ok("Tasks gefunden, aber keine mit businessKey=" + businessKey).build();
            }

            String taskId = (String) chosen.get("id");

            String completeBody = """
            { "workerId": "%s" }
            """.formatted(workerId);

            client
                .target(camundaUrl + "/" + taskId + "/complete")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(completeBody));

            return Response.ok("External Task abgeschlossen (topic=" + topic + ", businessKey=" + businessKey + ")").build();

        } finally {
            client.close();
        }
    }
}
