package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.client.*;
import jakarta.ws.rs.core.*;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * External Task Worker (Topic: terminvorschlag-senden)
 * - Holt mehrere External Tasks (fetchAndLock)
 * - Wählt die Task mit passendem businessKey aus
 * - Schließt genau diese Task ab
 */
@Path("/worker/terminvorschlag-senden")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class TerminvorschlagSendenWorker {

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String camundaUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDuration;

    @ConfigProperty(name = "probefahrt.worker.maxTasks")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.terminvorschlag")
    String topic;

    @POST
    @Path("/{businessKey}")
    public Response execute(@PathParam("businessKey") String businessKey) {

        int effectiveMaxTasks = Math.max(maxTasks, 10);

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
            """.formatted(workerId, effectiveMaxTasks, topic, lockDuration);

            Map<String, Object>[] tasks = client
                .target(camundaUrl + "/fetchAndLock")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(fetchBody), Map[].class);

            if (tasks == null || tasks.length == 0) {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity("Keine External Task gefunden (topic=" + topic + ")")
                    .build();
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
                return Response.status(Response.Status.NOT_FOUND)
                    .entity("Tasks gefunden, aber keine mit businessKey=" + businessKey + " (topic=" + topic + ")")
                    .build();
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
