package edu.thi.demo.jms;

// Geschrieben von nit2585 (Niklas Thurner)

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;

public class InstituteRoutes extends RouteBuilder {
    @Override
    public void configure() {

    	//do an inquiry and send out responses
        from("jms:queue:instituteInquiry").routeId("instituteInquiry")

				.unmarshal().json(JsonLibrary.Jackson, Map.class)
				.process(exchange -> {
					Map<String, Object> in = exchange.getIn().getBody(Map.class);

					String inquiryId = in.get("inquiryId").toString();
					exchange.setProperty("inquiryId", inquiryId);
					String mailAddress = in.get("mailAddress").toString();
					exchange.setProperty("mailAddress", mailAddress);

					Map<String, Object> contractDto = (Map<String, Object>) in.get("contractDto");
					Number loan = contractDto != null ? (Number) contractDto.get("loan") : null;
					Double interestRate = contractDto != null ? (Double) contractDto.get("interestRate") : null;

					exchange.setProperty("loan", loan);
					exchange.setProperty("interestRate", interestRate);

					String lender = contractDto != null ? (String) contractDto.get("lender") : null;
					exchange.setProperty("lender", lender);

					String borrower = contractDto != null ? (String) contractDto.get("borrower") : null;
					exchange.setProperty("borrower", borrower);

				})
            .setHeader("method", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
			.marshal().json(JsonLibrary.Jackson)
            .to("http://quarkus:8088/api/institutes/inquiry")

             // good offer
            .choice()
			.when(simple("${exchangeProperty.mailAddress} contains '@suited.goodOffer'"))
                .process((exchange) -> {

					String inquiryId = (String) exchange.getProperty("inquiryId");
                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Finanzinstitutzusagenachricht");
					map.put("correlationKeys", Map.of(
						"inquiryId", Map.of("value", inquiryId, "type", "String")
					));

					String borrower = (String) exchange.getProperty("borrower");
					String lender = (String) exchange.getProperty("lender");
					Number interestRate = (Number) exchange.getProperty("interestRate");
					Number loan = (Number) exchange.getProperty("loan");

					Map<String, Object> contractToSave = new HashMap<>();
					contractToSave.put("borrower", borrower);
					contractToSave.put("lender", lender);
					contractToSave.put("interestRate", interestRate);
					contractToSave.put("loan", loan);
					ObjectMapper om = new ObjectMapper();
					String contractJson = om.writeValueAsString(contractToSave);

                    Map<String, Object> processVariables = new HashMap<>();
					processVariables.put("contractToSave", Map.of(
							"value", contractJson,
							"type", "String"
					));
	                map.put("processVariables", processVariables);
                    exchange.getMessage().setBody(map);
                })

			// bad offer
			.otherwise()
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Finanzinstitutabsagenachricht");
					String inquiryId = (String) exchange.getProperty("inquiryId");
					map.put("correlationKeys", Map.of(
							"inquiryId", Map.of("value", inquiryId, "type", "String")
					));

					double interestRate = (double) exchange.getProperty("interestRate");
					interestRate = ThreadLocalRandom.current().nextDouble(interestRate, 8);

					boolean negotiable = interestRate <= 4.0;
					Map<String, Object> processVariables = new HashMap<>();
					processVariables.put("negotiable", Map.of(
							"value", negotiable,
							"type", "Boolean"
					));
					processVariables.put("newInterestRate", Map.of(
							"value", interestRate,
							"type", "Double"
					));
	                map.put("processVariables", processVariables);
	                exchange.getMessage().setBody(map);
	
	            })
			.end()

            .marshal().json()
            .setHeader("method", constant("POST"))
            .setHeader("Content-Type", constant("application/json"))
		.to("http://cibseven:8080/engine-rest/message");


        from("jms:queue:customerConfirmation").routeId("customerConfirmation")

				.unmarshal().json(JsonLibrary.Jackson, Map.class)
				.process(exchange -> {
					Map<String, Object> in = exchange.getIn().getBody(Map.class);

					String confirmationId = in.get("confirmationId").toString();
					exchange.setProperty("confirmationId", confirmationId);

					Map<String, Object> contractDto = (Map<String, Object>) in.get("contract");
					Double interestRate = contractDto != null ? (Double) contractDto.get("interestRate") : null;

					exchange.setProperty("interestRate", interestRate);
				})

             // good offer
            .choice()
            	.when(exchange -> {
					double r = (double) exchange.getProperty("interestRate");
					return r < 3.0;
				})
                .process((exchange) -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Kundenzusagenachricht");
					String confirmationId = (String) exchange.getProperty("confirmationId");
					map.put("correlationKeys", Map.of(
							"confirmationId", Map.of("value", confirmationId, "type", "String")
					));
                    exchange.getMessage().setBody(map);
                })

            // bad offer
            .otherwise()
	            .process((exchange) -> {
	                Map<String, Object> map = new HashMap<>();
	                map.put("messageName", "Kundenabsagenachricht");
					String confirmationId = (String) exchange.getProperty("confirmationId");
					map.put("correlationKeys", Map.of(
							"confirmationId", Map.of("value", confirmationId, "type", "String")
					));
					Map<String, Object> processVariables = new HashMap<>();
					boolean continuation = ThreadLocalRandom.current().nextBoolean();
					processVariables.put("continuation", Map.of(
							"value", continuation,
							"type", "Boolean"
					));
					map.put("processVariables", processVariables);
	                exchange.getMessage().setBody(map);
	            })
            .end()

            .marshal().json()
            .setHeader("method", constant("POST"))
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