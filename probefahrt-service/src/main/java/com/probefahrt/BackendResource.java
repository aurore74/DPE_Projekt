package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.apache.camel.ProducerTemplate;

/**
 * Author: Ursule Kouekem
 * Responsibility:
 * - Simuliert Backend-System
 * - Startet / korreliert BPMN-Prozesse
 * - Sendet Nachrichten an JMS (Camel)
 */
@Path("/backend")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class BackendResource {

    @Inject
    CamundaClient camunda;

    @Inject
    ProducerTemplate producer;

    /* =========================
       Health / Ping
       ========================= */

    @GET
    @Path("/ping")
    public String ping() {
        return "backend ok";
    }

    /* =========================
       Prozess starten
       ========================= */



    @POST
    @Path("/start/{requestId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response start(
            @PathParam("requestId") String requestId,
            StartRequest body
    ) {

        String result = camunda.startByMessage(
                requestId,
                body.fahrzeugVerfuegbar,
                body.alternativeGefunden
        );

        return Response.ok(result).build();
    }

    /* =========================
       BPMN Message Correlation
       ========================= */

    @POST
    @Path("/terminvorschlag/{requestId}")
    public Response terminvorschlag(@PathParam("requestId") String requestId) {
        return Response.ok(
                camunda.correlateMessage("Terminvorschlag", requestId)
        ).build();
    }

    @POST
    @Path("/terminbestaetigt/{requestId}")
    public Response terminBestaetigt(@PathParam("requestId") String requestId) {
        return Response.ok(
                camunda.correlateMessage("Terminbestaetigt", requestId)
        ).build();
    }

    @POST
    @Path("/terminabgesagt/{requestId}")
    public Response terminAbgesagt(@PathParam("requestId") String requestId) {
        return Response.ok(
                camunda.correlateMessage("Terminabgesagt", requestId)
        ).build();
    }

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

    /**
     *
     * Beispiel:
     * POST /backend/message/Terminvorschlag/R508
     */
    @POST
    @Path("/message/{messageName}/{requestId}")
    public Response message(
            @PathParam("messageName") String messageName,
            @PathParam("requestId") String requestId
    ) {
        return Response.ok(
                camunda.correlateMessage(messageName, requestId)
        ).build();
    }

    /* =========================
       JMS → Camel
       ========================= */

    @POST
    @Path("/terminanfrage")
    @Consumes(MediaType.APPLICATION_XML)
    public Response sendTerminanfrage(String xmlBody) {

        producer.sendBody(
                "activemq:queue:terminanfrage.queue",
                xmlBody
        );

        return Response.ok(
                "Terminanfrage in JMS Queue gesendet"
        ).build();
    }

    @POST
    @Path("/terminbestaetigung")
    @Consumes(MediaType.APPLICATION_XML)
    public Response sendTerminbestaetigung(String xmlBody) {

        producer.sendBody(
                "activemq:queue:terminbestaetigung.queue",
                xmlBody
        );

        return Response.ok(
                "Terminbestätigung (XML) in JMS Queue gesendet"
        ).build();
    }

    /**
     * Test:
     * POST http://localhost:8088/backend/terminbestaetigung-json
     * Content-Type: application/json
     * Body:
     * {
     *   "requestId": "R601",
     *   "vehicle": "Golf-7",
     *   "slot": "2026-01-20T10:00Z",
     *   "status": "confirmed"
     * }
     */
    @POST
    @Path("/terminbestaetigung-json")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response sendTerminbestaetigungJson(String jsonBody) {

        producer.sendBody(
                "activemq:queue:terminbestaetigung.queue",
                jsonBody
        );

        return Response.ok(
                "Terminbestätigung (JSON) in JMS Queue gesendet"
        ).build();
    }

    @POST
    @Path("/terminabsage")
    @Consumes(MediaType.APPLICATION_XML)
    public Response sendTerminabsage(String xmlBody) {

        producer.sendBody(
                "activemq:queue:terminabsage.queue",
                xmlBody
        );

        return Response.ok(
                "Terminabsage in JMS Queue gesendet"
        ).build();
    }

    /* =========================
       DTO
       ========================= */

    public static class StartRequest {
        public Boolean fahrzeugVerfuegbar;
        public Boolean alternativeGefunden;
    }
}
