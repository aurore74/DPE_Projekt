package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.client.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Map;

@Path("/worker/anfrage-validieren")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class AnfrageValidierenWorker {

    /**
     * Verantwortlich: Ursule Kouekem
     *
     * External Task Worker:
     * - Holt eine Task (Topic: anfrage-validieren)
     * - Setzt Prozessvariable fahrzeugVerfuegbar (Boolean)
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

    @ConfigProperty(name = "probefahrt.worker.topic.anfrageValidieren")
    String topic;

    @POST
    public Response execute(@QueryParam("available") Boolean available) {

        boolean fahrzeugVerfuegbar = (available != null) ? available : true;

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
                "fahrzeugVerfuegbar": { "value": %s, "type": "Boolean" }
              }
            }
            """.formatted(workerId, fahrzeugVerfuegbar);

            client
                .target(camundaUrl + "/" + taskId + "/complete")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.json(completeBody));

            return Response.ok("Task abgeschlossen: fahrzeugVerfuegbar=" + fahrzeugVerfuegbar).build();

        } finally {
            client.close();
        }
    }
}
