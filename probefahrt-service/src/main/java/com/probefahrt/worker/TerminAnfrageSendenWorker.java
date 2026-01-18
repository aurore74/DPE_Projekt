package com.probefahrt.worker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.apache.camel.ProducerTemplate;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;

import java.util.Map;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * External Task Worker:
 * - Holt eine External Task (Topic: terminanfrage-senden)
 * - Liest businessKey als requestId
 * - Sendet XML Terminanfrage asynchron in ActiveMQ
 * - Schließt anschließend die Task ab
 */
@ApplicationScoped
@Path("/worker/terminanfrage-senden")
@Produces(MediaType.TEXT_PLAIN)
public class TerminAnfrageSendenWorker {

    @ConfigProperty(name = "probefahrt.worker.camunda.externalTaskUrl")
    String externalTaskUrl;

    @ConfigProperty(name = "probefahrt.worker.id")
    String workerId;

    @ConfigProperty(name = "probefahrt.worker.lockDurationMs")
    long lockDurationMs;

    @ConfigProperty(name = "probefahrt.worker.maxTasks", defaultValue = "1")
    int maxTasks;

    @ConfigProperty(name = "probefahrt.worker.topic.terminanfrage")
    String topicName;

    @ConfigProperty(name = "probefahrt.queue.terminanfrage")
    String terminanfrageQueue;

    @ConfigProperty(name = "probefahrt.demo.vehicle", defaultValue = "Golf-7")
    String demoVehicle;

    @ConfigProperty(name = "probefahrt.demo.slot", defaultValue = "2026-01-20T10:00Z")
    String demoSlot;

    @Inject
    ProducerTemplate producer;

    @POST
    public Response execute() {

        Client client = ClientBuilder.newClient();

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

        Map<String, Object> task = tasks[0];
        String taskId = (String) task.get("id");
        String businessKey = task.get("businessKey") != null ? task.get("businessKey").toString() : "UNKNOWN";

        // 2) XML bauen (RequestId = businessKey)
        String xml = "<appointment type='AppointmentProposed' id='A" + System.currentTimeMillis()
                + "' requestId='" + businessKey
                + "' vehicle='" + demoVehicle
                + "' slot='" + demoSlot + "'/>";

        // 3) JMS senden
        producer.sendBody(terminanfrageQueue, xml);

        // 4) Task abschließen
        String completeBody = """
        { "workerId": "%s" }
        """.formatted(workerId);

        client
            .target(externalTaskUrl + "/" + taskId + "/complete")
            .request(MediaType.APPLICATION_JSON)
            .post(Entity.json(completeBody));

        client.close();

        return Response.ok("Task abgeschlossen + JMS gesendet (requestId=" + businessKey + ")").build();
    }
}
