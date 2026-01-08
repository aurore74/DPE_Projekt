package com.probefahrt;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/backend")
@Produces(MediaType.TEXT_PLAIN)
public class BackendResource {

  @Inject
  CamundaClient camunda;

  @POST
  @Path("/start/{requestId}")
  @Consumes(MediaType.APPLICATION_JSON)
  public Response startProcess(@PathParam("requestId") String requestId, StartRequest body) {

    Boolean fahrzeugVerfuegbar = body != null ? body.fahrzeugVerfuegbar : null;
    Boolean alternativeGefunden = body != null ? body.alternativeGefunden : null;

    String result = camunda.startByMessage(requestId, fahrzeugVerfuegbar, alternativeGefunden);
    return Response.ok(result).build();
  }

  @GET
  @Path("/ping")
  public String ping() {
    return "backend ok";
  }

  public static class StartRequest {
    public Boolean fahrzeugVerfuegbar;
    public Boolean alternativeGefunden;
  }
}
