package edu.thi.demo.jms;

import java.util.HashMap;
import java.util.Map;

import org.apache.camel.builder.RouteBuilder;

public class InstituteRoutes  extends RouteBuilder {
    @Override
    public void configure() {

    	//do a inquiry and send out responses
        from("jms:queue:instituteInquiry").routeId("instituteInquiry")
            .convertBodyTo(String.class)
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://quarkus:8088/api/institutes/inquiry")

             // good offer
            .choice()
			.when(simple("${body[eMail].contains('@suited.goodOffer')}"))
                .process((exchange) -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Finanzinstitutzusagenachricht");
                 
                    Map<String, Object> localVariables = new HashMap<>();
	                localVariables.put("contractToSave", Map.of("loan", 15000, "rate", 1.2, "period", "5J" ));
	                map.put("processVariablesLocal", localVariables);
                    exchange.getMessage().setBody(map);

                })

			// bad offer
			.when(simple("${body[eMail].contains('@suited.badOffer')}"))
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Finanzinstitutzusagenachricht");
	             
	                Map<String, Object> localVariables = new HashMap<>();
	                double randomValue = java.util.concurrent.ThreadLocalRandom.current().nextDouble(1.9, 6.8);
	                localVariables.put("contractToSave", Map.of("loan", 15000, "rate", randomValue, "period", "8J" ));
	                map.put("processVariablesLocal", localVariables);
	                exchange.getMessage().setBody(map);
	
	            })

            // no offer
            .otherwise()
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Finanzinstitutabsagenachricht");
	                exchange.getMessage().setBody(map);
	            })
            .end()

            .marshal().json()
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://cibseven:8080/engine-rest/message");
        


    	//send contract to customer for confirmation
        from("jms:queue:instituteInquiry").routeId("customerConfirmation")
            .convertBodyTo(String.class)
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://quarkus:8088/api/institutes/inquiry")

             // good offer
            .choice()
            	.when(simple("${body.contract.rate} < 2"))
                .process((exchange) -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Kundenzusagenachricht");
                 
                    Map<String, Object> localVariables = new HashMap<>();
	                localVariables.put("contractToSave", Map.of("loan", 15000, "rate", 1.2, "period", "5J" ));
	                map.put("processVariablesLocal", localVariables);
                    exchange.getMessage().setBody(map);

                })

            // bad offer
            .otherwise()
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Kundenabsagenachricht");
	             
	                Map<String, Object> localVariables = new HashMap<>();
	                double randomValue = java.util.concurrent.ThreadLocalRandom.current().nextDouble(1.9, 6.8);
	                localVariables.put("contractToSave", Map.of("loan", 15000, "rate", randomValue, "period", "8J" ));
	                map.put("processVariablesLocal", localVariables);
	                exchange.getMessage().setBody(map);
	
	            })
            .end()

            .marshal().json()
            .setHeader("CamelHttpMethod", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
            .to("http://cibseven:8080/engine-rest/message");



        // negotiations successful
        from("jms:queue:success").routeId("success")
        .convertBodyTo(String.class)
        	.log("The contract negotiations were successful.");

        // send an abort message
        from("jms:queue:abortProcess").routeId("abortProcess")
        .convertBodyTo(String.class)
            .log("${body}");
    }
}