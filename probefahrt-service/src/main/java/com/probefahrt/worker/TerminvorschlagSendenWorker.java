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
 * External Task Worker (Topic: terminvorschlag-senden)
 * - Holt mehrere Tasks (fetchAndLock)
 * - Wählt die Task mit passendem businessKey aus
 * - Schließt genau diese Task ab
 */
@Path("/worker/terminvorschlag-senden")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class TerminvorschlagSendenWorker {

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String externalTaskUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDurationMs;

    @ConfigProperty(name = "probefahrt.worker.maxTasks", defaultValue = "10")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.terminvorschlag")
    String topicName;

    @POST
    @Path("/{businessKey}")
    public Response execute(@PathParam("businessKey") String businessKey) {

        Client client = ClientBuilder.newClient();
        try {
            // 1) Fetch & Lock
            String fetchBody = """
            {
              "workerId": "%s",
              "maxTasks": %d,
              "usePriority": true,
              "topics": [
                { "topicName": "%s", "lockDuration": %d }
              ]
            }
            """.formatted(workerId, maxTasks, topicName, lockDurationMs);

            Map<String, Object>[] tasks = client
                    .target(externalTaskUrl + "/fetchAndLock")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(fetchBody), Map[].class);

            if (tasks == null || tasks.length == 0) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("Keine External Task gefunden (topic=" + topicName + ")")
                        .build();
            }

            // 2) Task nach businessKey auswählen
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
                        .entity("Tasks gefunden, aber keine mit businessKey=" + businessKey + " (topic=" + topicName + ")")
                        .build();
            }

            String taskId = (String) chosen.get("id");

            // 3) Complete
            String completeBody = """
            { "workerId": "%s" }
            """.formatted(workerId);

            client.target(externalTaskUrl + "/" + taskId + "/complete")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(completeBody));

            return Response.ok("Task abgeschlossen (topic=" + topicName + ", businessKey=" + businessKey + ")").build();

        } finally {
            client.close();
        }
    }
}
