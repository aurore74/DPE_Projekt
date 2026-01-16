package com.probefahrt;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.apache.camel.ProducerTemplate;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Verantwortlich: Ursule Kouekem
 *
 * Zweck:
 * - Simuliert ein Backend-System über REST
 * - Startet / korreliert BPMN-Prozesse (CamundaClient)
 * - Sendet Nachrichten in JMS Queues (ActiveMQ -> Camel Routes)
 */
@Path("/backend")
@ApplicationScoped
@Produces(MediaType.TEXT_PLAIN)
public class BackendResource {

    @Inject
    CamundaClient camunda;

    @Inject
    ProducerTemplate producer;

    @ConfigProperty(name = "probefahrt.queue.terminanfrage")
    String terminanfrageQueue;

    @ConfigProperty(name = "probefahrt.queue.terminbestaetigung")
    String terminbestaetigungQueue;

    @ConfigProperty(name = "probefahrt.queue.terminabsage")
    String terminabsageQueue;

    // =========================
    // Ping / Health
    // =========================
    @GET
    @Path("/ping")
    public String ping() {
        return "backend ok";
    }

    // =========================
    // Prozess starten (Message Start Event)
    // =========================
    @POST
    @Path("/start/{requestId}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response start(@PathParam("requestId") String requestId, StartRequest body) {

        if (requestId == null || requestId.isBlank()) {
            return Response.status(400).entity("requestId fehlt").build();
        }

        Boolean fahrzeugVerfuegbar = (body != null) ? body.fahrzeugVerfuegbar : null;
        Boolean alternativeGefunden = (body != null) ? body.alternativeGefunden : null;

        String result = camunda.startByMessage(requestId, fahrzeugVerfuegbar, alternativeGefunden);
        return Response.ok(result).build();
    }

    // =========================
    // Message Correlation (Catch Events)
    // =========================

    // Für Demo/Lesbarkeit: feste Endpunkte
    @POST
    @Path("/terminvorschlag/{requestId}")
    public Response terminvorschlag(@PathParam("requestId") String requestId) {
        return Response.ok(camunda.correlateMessage("Terminvorschlag", requestId)).build();
    }

    @POST
    @Path("/terminbestaetigt/{requestId}")
    public Response terminBestaetigt(@PathParam("requestId") String requestId) {
        return Response.ok(camunda.correlateMessage("Terminbestaetigt", requestId)).build();
    }

    @POST
    @Path("/terminabgesagt/{requestId}")
    public Response terminAbgesagt(@PathParam("requestId") String requestId) {
        return Response.ok(camunda.correlateMessage("Terminabgesagt", requestId)).build();
    }

    @POST
    @Path("/probefahrtabgeschlossen/{requestId}")
    public Response probefahrtAbgeschlossen(@PathParam("requestId") String requestId) {
        return Response.ok(camunda.correlateMessage("Probefahrtabgeschlossen", requestId)).build();
    }

    @POST
    @Path("/feedback/{requestId}")
    public Response feedback(@PathParam("requestId") String requestId) {
        return Response.ok(camunda.correlateMessage("Feedback", requestId)).build();
    }

    /**
     * Generischer Endpoint (praktisch, wenn neue Message-Namen dazukommen).
     *
     * Beispiel:
     * POST /backend/message/Terminvorschlag/R508
     */
    @POST
    @Path("/message/{messageName}/{requestId}")
    public Response message(@PathParam("messageName") String messageName,
                            @PathParam("requestId") String requestId) {

        if (messageName == null || messageName.isBlank()) {
            return Response.status(400).entity("messageName fehlt").build();
        }
        if (requestId == null || requestId.isBlank()) {
            return Response.status(400).entity("requestId fehlt").build();
        }

        return Response.ok(camunda.correlateMessage(messageName, requestId)).build();
    }

    // =========================
    // JMS -> Camel (Backend simuliert Events)
    // =========================

    @POST
    @Path("/terminanfrage")
    @Consumes(MediaType.APPLICATION_XML)
    public Response sendTerminanfrage(String xmlBody) {

        if (xmlBody == null || xmlBody.isBlank()) {
            return Response.status(400).entity("XML Body fehlt").build();
        }

        producer.sendBody(terminanfrageQueue, xmlBody);
        return Response.ok("Terminanfrage in JMS Queue gesendet").build();
    }

    @POST
    @Path("/terminbestaetigung-json")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response sendTerminbestaetigungJson(String jsonBody) {

        if (jsonBody == null || jsonBody.isBlank()) {
            return Response.status(400).entity("JSON Body fehlt").build();
        }

        producer.sendBody(terminbestaetigungQueue, jsonBody);
        return Response.ok("Terminbestätigung (JSON) in JMS Queue gesendet").build();
    }

    @POST
    @Path("/terminabsage")
    @Consumes(MediaType.APPLICATION_XML)
    public Response sendTerminabsage(String xmlBody) {

        if (xmlBody == null || xmlBody.isBlank()) {
            return Response.status(400).entity("XML Body fehlt").build();
        }

        producer.sendBody(terminabsageQueue, xmlBody);
        return Response.ok("Terminabsage in JMS Queue gesendet").build();
    }

    // =========================
    // DTO
    // =========================
    public static class StartRequest {
        public Boolean fahrzeugVerfuegbar;
        public Boolean alternativeGefunden;
    }
}
