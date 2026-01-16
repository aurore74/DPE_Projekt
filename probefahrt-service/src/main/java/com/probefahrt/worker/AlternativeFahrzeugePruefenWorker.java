package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.client.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

@Path("/worker/alternative-fahrzeuge-pruefen")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class AlternativeFahrzeugePruefenWorker {

    /**
     * Verantwortlich: Ursule Kouekem
     
     *
     * External Task Worker:
     * - Holt eine Task (Topic: alternative-fahrzeuge-pruefen)
     * - Setzt Prozessvariable alternativeGefunden (Boolean)
     * - Schließt die Task ab
     */

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String camundaUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDuration;

    @ConfigProperty(name = "probefahrt.worker.maxTasks")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.alternativePruefen")
    String topic;

    @POST
    public Response execute(@QueryParam("alternative") Boolean alternative) {

        boolean alternativeGefunden = (alternative != null) ? alternative : false;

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
            {
              "workerId": "%s",
              "variables": {
                "alternativeGefunden": { "value": %s, "type": "Boolean" }
              }
            }
            """.formatted(workerId, alternativeGefunden);

            client
                .target(camundaUrl + "/" + taskId + "/complete")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(completeBody));

            return Response.ok("Task abgeschlossen: alternativeGefunden=" + alternativeGefunden).build();

        } finally {
            client.close();
        }
    }
}
