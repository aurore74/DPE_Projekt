package edu.thi.demo.jms;

import java.util.HashMap;
import java.util.Map;

import org.apache.camel.builder.RouteBuilder;

public class CarVendorRoutes  extends RouteBuilder {
    @Override
    public void configure() {

    	//do a inquiry and send out responses
        from("jms:queue:vendorInquiry").routeId("vendorInquiry")
            .convertBodyTo(String.class)
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://quarkus:8088/api/carVendors/inquiry")

             // good offer
            .choice()
            	.when(simple("${body[eMail].contains('@suited.goodOffer')}"))
                .process((exchange) -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Händlerzusagenachricht");
                 
                    Map<String, Integer> localVariables = new HashMap<>();
	                localVariables.put("Costs", 15000);
	                map.put("processVariablesLocal", localVariables);
                    exchange.getMessage().setBody(map);

                })

            // bad offer
			.when(simple("${body[eMail].contains('@suited.badOffer')}"))
				.process((exchange) -> {
					Map<String, Object> map = new HashMap<>();
					map.put("messageName", "Händlerzusagenachricht");

					Map<String, Integer> localVariables = new HashMap<>();
					int randomValue = java.util.concurrent.ThreadLocalRandom.current().nextInt(16400, 22001);
					localVariables.put("Costs", randomValue);
					map.put("processVariablesLocal", localVariables);
					exchange.getMessage().setBody(map);

				})

            // no offer
            .otherwise()
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Händlerabsagenachricht");
	                exchange.getMessage().setBody(map);
	            })
            .end()

            .marshal().json()
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://cibseven:8080/engine-rest/message");

        // send a list of offers
		from("jms:queue:offerList").routeId("offerList")
			.convertBodyTo(String.class)
				.log("The customer was sent a list of offers regarding their request.")
			.unmarshal().json()   // body becomes Map
			.split(simple("${body[offers]}"))
				.log("Offer: ${body}")
			.end();

        // send an abort message
        from("jms:queue:abort").routeId("abort")
        .convertBodyTo(String.class)
            .log("${body}");
    }
}
