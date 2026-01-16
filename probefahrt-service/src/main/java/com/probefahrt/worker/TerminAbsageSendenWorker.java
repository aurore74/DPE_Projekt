package com.probefahrt.worker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.client.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

@ApplicationScoped
@Path("/worker/terminabsage-senden")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class TerminAbsageSendenWorker {

    /**
     * Verantwortlich: Ursule Kouekem
     *
     * External Task Worker:
     * - Holt eine External Task (Topic: terminabsage-senden)
     * - Schließt die Task ab (complete)
     */

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String camundaUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDuration;

    @ConfigProperty(name = "probefahrt.worker.maxTasks")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.terminabsage")
    String topic;

    @POST
    public Response execute() {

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

            String taskId = (String) tasks[0].get("id");

            String completeBody = """
            { "workerId": "%s" }
            """.formatted(workerId);

            client
                .target(camundaUrl + "/" + taskId + "/complete")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(completeBody));

            return Response.ok("External Task abgeschlossen (topic=" + topic + ")").build();

        } finally {
            client.close();
        }
    }
}
