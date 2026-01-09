package com.probefahrt;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.camel.ProducerTemplate;


@Path("/backend/absage")
@Produces(MediaType.TEXT_PLAIN)
@Consumes(MediaType.APPLICATION_JSON)
public class BackendResource {

    @Inject
    CamundaClient camunda;

    /**
     * Gesundheitscheck – muss IMMER funktionieren
     */
    @GET
    @Path("/ping")
    public String ping() {
        return "backend ok";
    }

    /**
     * Startet den Prozess über das Message-Start-Event
     * Message-Name: Probefahrt-Anfrage
     */
    @POST
    @Path("/start/{requestId}")
    public Response start(@PathParam("requestId") String requestId,
                          StartRequest body) {

        String result = camunda.startByMessage(
                requestId,
                body.fahrzeugVerfuegbar,
                body.alternativeGefunden
        );

        return Response.ok(result).build();
    }

    /**
     * Terminvorschlag senden
     */
    @POST
    @Path("/terminvorschlag/{requestId}")
    public Response terminvorschlag(@PathParam("requestId") String requestId) {
        return Response.ok(
                camunda.correlateMessage("Terminvorschlag", requestId)
        ).build();
    }

    /**
     * Termin bestätigt
     */
   @POST
@Path("/terminbestaetigt/{requestId}")
public Response terminBestaetigt(@PathParam("requestId") String requestId) {
    return Response.ok(
        camunda.correlateMessage("Terminbestaetigt", requestId)
    ).build();
}


    /**
     * Termin abgesagt
     */
    @POST
    @Path("/terminabgesagt/{requestId}")
    public Response terminAbgesagt(@PathParam("requestId") String requestId) {
        return Response.ok(
                camunda.correlateMessage("Terminabgesagt", requestId)
        ).build();
    }

    /**
     * Probefahrt abgeschlossen
     */
   @POST
@Path("/probefahrtabgeschlossen/{requestId}")
public Response probefahrtAbgeschlossen(@PathParam("requestId") String requestId) {
    return Response.ok(
        camunda.correlateMessage("Probefahrtabgeschlossen", requestId)
    ).build();
}

@POST
@Path("/feedback/{requestId}")
public Response feedback(@PathParam("requestId") String requestId) {
    return Response.ok(
        camunda.correlateMessage("Feedback", requestId)
    ).build();
}


    @Inject
    ProducerTemplate producer;

    @POST
    public Response sendAbsage(String body) {

        producer.sendBody("activemq:queue:probefahrt.absage", body);

        return Response.ok("Absage-Nachricht in JMS Queue gesendet").build();
    }

    /**
     * DTO für den Start
     */
    public static class StartRequest {
        public Boolean fahrzeugVerfuegbar;
        public Boolean alternativeGefunden;
    }
}
