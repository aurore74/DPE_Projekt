package com.probefahrt;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.apache.camel.ProducerTemplate;

@Path("/backend")
@Consumes(MediaType.TEXT_PLAIN)
@Produces(MediaType.TEXT_PLAIN)
public class BackendResource {

  @Inject
  ProducerTemplate producer;

  /**
   * sendet eine  XML Nachricht  in der queue ActiveMQ: probefahrt.events
   * 
   */
  @POST
  @Path("/send")
  public Response sendToQueue(String body) {
    if (body == null || body.isBlank()) {
      return Response.status(400).entity("Body vide. Envoie un XML.").build();
    }

    producer.sendBody("activemq:queue:probefahrt.events", body);
    return Response.ok("OK envoyé dans probefahrt.events").build();
  }

  /**
   * klein ping
   */
  @GET
  @Path("/ping")
  public String ping() {
    return "backend ok";
  }
}
