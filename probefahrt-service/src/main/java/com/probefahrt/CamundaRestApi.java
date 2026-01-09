package com.probefahrt;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/engine-rest/message")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RegisterRestClient(configKey = "camunda-api")
public interface CamundaRestApi {

    @POST
    String startByMessage(MessageRequest request);

    @POST
    String correlateMessage(MessageRequest request);
}
