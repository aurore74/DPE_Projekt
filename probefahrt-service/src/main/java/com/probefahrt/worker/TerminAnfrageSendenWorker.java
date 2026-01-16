package com.probefahrt.worker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.client.*;
import jakarta.ws.rs.core.*;
import org.apache.camel.ProducerTemplate;

import java.util.Map;

@Path("/worker/terminanfrage-senden")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class TerminAnfrageSendenWorker {

    private static final String CAMUNDA_URL = "http://localhost:8080/engine-rest/external-task";

    @Inject
    ProducerTemplate producer;

    @POST
    @Path("/{requestId}")
    public Response execute(@PathParam("requestId") String requestId) {

        Client client = ClientBuilder.newClient();

        // 1) Fetch&Lock
        String fetchBody = """
        {
          "workerId": "probefahrt-worker",
          "maxTasks": 10,
          "usePriority": true,
          "topics": [
            { "topicName": "terminanfrage-senden", "lockDuration": 10000 }
          ]
        }
        """;

        Map<String, Object>[] tasks = client
            .target(CAMUNDA_URL + "/fetchAndLock")
            .request(MediaType.APPLICATION_JSON)
            .post(Entity.json(fetchBody), Map[].class);

        if (tasks == null || tasks.length == 0) {
            return Response.ok("Keine External Task gefunden (topic terminanfrage-senden)").build();
        }

        // 2) Finde die Task mit passendem businessKey
        Map<String, Object> chosen = null;
        for (Map<String, Object> t : tasks) {
            Object bk = t.get("businessKey");
            if (bk != null && requestId.equals(bk.toString())) {
                chosen = t;
                break;
            }
        }

        if (chosen == null) {
            return Response.ok("Tasks gefunden, aber keine mit businessKey=" + requestId).build();
        }

        String taskId = (String) chosen.get("id");

        // 3) Prozess -> JMS 
        String xml = "<appointment type='AppointmentProposed' id='A0001' requestId='" + requestId
                + "' vehicle='Golf-7' slot='2026-01-20T10:00Z'/>";

        producer.sendBody("activemq:queue:terminanfrage.queue", xml);

        // 4) Complete
        String completeBody = """
        { "workerId": "probefahrt-worker" }
        """;

        client.target(CAMUNDA_URL + "/" + taskId + "/complete")
            .request(MediaType.APPLICATION_JSON)
            .post(Entity.json(completeBody));

        return Response.ok("External Task abgeschlossen + JMS gesendet (requestId=" + requestId + ")").build();
    }
}
