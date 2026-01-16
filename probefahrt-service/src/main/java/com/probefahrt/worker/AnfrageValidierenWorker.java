package com.probefahrt.worker;

import jakarta.enterprise.context.ApplicationScoped;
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
 * External Task Worker (Topic: anfrage-validieren)
 * - Holt Tasks via fetchAndLock
 * - Wählt (optional) die Task mit passendem businessKey
 * - Setzt Prozessvariable "fahrzeugVerfuegbar"
 * - Schließt anschließend die Task ab
 */
@ApplicationScoped
@Path("/worker/anfrage-validieren")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class AnfrageValidierenWorker {

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String externalTaskUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDurationMs;

    @ConfigProperty(name = "probefahrt.worker.maxTasks", defaultValue = "10")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.anfrageValidieren")
    String topicName;

    /**
     * Variante A: Ohne BusinessKey in der URL
     * -> nimmt einfach die erste passende Task
     * Beispiel:
     * POST /worker/anfrage-validieren?available=true
     */
    @POST
    public Response execute(@QueryParam("available") Boolean available) {
        return executeInternal(null, available);
    }

    /**
     * Variante B: Mit BusinessKey in der URL
     * -> wählt gezielt die Task der richtigen Prozessinstanz
     * Beispiel:
     * POST /worker/anfrage-validieren/R200?available=true
     */
    @POST
    @Path("/{businessKey}")
    public Response executeForBusinessKey(
            @PathParam("businessKey") String businessKey,
            @QueryParam("available") Boolean available
    ) {
        return executeInternal(businessKey, available);
    }

    private Response executeInternal(String businessKeyFilter, Boolean available) {

        boolean fahrzeugVerfuegbar = (available != null) ? available : true;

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
                return Response.ok("Keine External Task gefunden (Topic=" + topicName + ")").build();
            }

            // 2) Task auswählen (optional nach businessKey filtern)
            Map<String, Object> chosen = null;

            if (businessKeyFilter == null || businessKeyFilter.isBlank()) {
                chosen = tasks[0];
            } else {
                for (Map<String, Object> t : tasks) {
                    Object bk = t.get("businessKey");
                    if (bk != null && businessKeyFilter.equals(bk.toString())) {
                        chosen = t;
                        break;
                    }
                }
            }

            if (chosen == null) {
                return Response.ok("Tasks gefunden, aber keine mit businessKey=" + businessKeyFilter).build();
            }

            String taskId = (String) chosen.get("id");
            String businessKey = chosen.get("businessKey") != null
                    ? chosen.get("businessKey").toString()
                    : "UNKNOWN";

            // 3) Complete (Prozessvariable setzen)
            String completeBody = """
            {
              "workerId": "%s",
              "variables": {
                "fahrzeugVerfuegbar": { "value": %s, "type": "Boolean" }
              }
            }
            """.formatted(workerId, fahrzeugVerfuegbar);

            client
                    .target(externalTaskUrl + "/" + taskId + "/complete")
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.json(completeBody));

            return Response.ok(
                    "Task abgeschlossen (requestId=" + businessKey + ", fahrzeugVerfuegbar=" + fahrzeugVerfuegbar + ")"
            ).build();

        } finally {
            client.close();
        }
    }
}
