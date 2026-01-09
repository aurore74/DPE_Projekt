package com.probefahrt.worker;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;

/**
 * - Simulierter External Task Worker für CIB seven
 * - Bearbeitet alle Send Tasks (terminanfrage, vorschlag, bestaetigung, absage)
 */
@ApplicationScoped
@Path("/worker")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.TEXT_PLAIN)
public class ExternalTaskWorkerResource {

    @POST
    @Path("/{topic}")
    public Response handleExternalTask(
            @PathParam("topic") String topic,
            Map<String, Object> payload
    ) {

        //  Simulation der Verarbeitung
        System.out.println("🔧 External Task empfangen");
        System.out.println("Topic: " + topic);
        System.out.println("Payload: " + payload);

        // Hier würde normalerweise:
        // - JMS gesendet
        // - Camel Route getriggert
        // - REST Call gemacht
        // - Task via Camunda REST completed werden

        return Response.ok(
            "External Task '" + topic + "' erfolgreich verarbeitet"
        ).build();
    }
}
