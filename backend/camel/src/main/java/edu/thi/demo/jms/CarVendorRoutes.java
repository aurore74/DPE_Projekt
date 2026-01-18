package edu.thi.demo.jms;

// Geschrieben von nit2585 (Niklas Thurner)

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.support.TypeConverterSupport;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

public class CarVendorRoutes extends RouteBuilder {

    @Override
    public void configure() {

        //KI-Generiert Anfang

        registerNumberConverter(Integer.class, Integer::valueOf);
        registerNumberConverter(Long.class, Long::valueOf);
        registerNumberConverter(Double.class, Double::valueOf);

        onException(HttpOperationFailedException.class)
                .onWhen(exchange -> {
                    HttpOperationFailedException e =
                            exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);
                    return e != null && e.getStatusCode() == 400;
                })
                .maximumRedeliveries(20)
                .redeliveryDelay(200L)
                .useExponentialBackOff()
                .backOffMultiplier(1.5d)
                .maximumRedeliveryDelay(5000L)
                .retryAttemptedLogLevel(LoggingLevel.WARN)
                .logRetryAttempted(true)
                .handled(false);

        //KI-Generiert Ende

        // do a inquiry and send out responses
        from("jms:queue:vendorInquiry").routeId("vendorInquiry")
                .unmarshal().json(JsonLibrary.Jackson, Map.class)
                .process(exchange -> {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> in = exchange.getIn().getBody(Map.class);

                    String inquiryId = in.get("inquiryId").toString();
                    exchange.setProperty("inquiryId", inquiryId);

                    String mailAddress = in.get("mailAddress").toString();
                    exchange.setProperty("mailAddress", mailAddress);

                    String carType = in.get("carType").toString();
                    exchange.setProperty("carType", carType);
                })

                .setHeader("method", constant("POST"))
                .setHeader("Content-Type", constant("application/json"))
                .marshal().json(JsonLibrary.Jackson)
                .to("http://quarkus:8088/api/carVendors/inquiry")

                // offer
                .choice()
                .when(simple("${exchangeProperty.mailAddress} contains '@suited.goodOffer'"))
                .process(exchange -> {
                    String inquiryId = (String) exchange.getProperty("inquiryId");

                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Händlerzusagenachricht");
                    map.put("correlationKeys", Map.of(
                            "inquiryId", Map.of("value", inquiryId, "type", "String")
                    ));

                    Map<String, Object> processVariables = new HashMap<>();
                    processVariables.put("costs", Map.of(
                            "value", ThreadLocalRandom.current().nextInt(10000, 20001),
                            "type", "Integer"
                    ));
                    map.put("processVariables", processVariables);

                    exchange.getMessage().setBody(map);
                })

                // no offer
                .otherwise()
                .process(exchange -> {
                    String inquiryId = (String) exchange.getProperty("inquiryId");

                    Map<String, Object> map = new HashMap<>();
                    map.put("messageName", "Händlerabsagenachricht");
                    map.put("correlationKeys", Map.of(
                            "inquiryId", Map.of("value", inquiryId, "type", "String")
                    ));

                    exchange.getMessage().setBody(map);
                })
                .end()

                .marshal().json()
                .setHeader("method", constant("POST"))
                .setHeader("Content-Type", constant("application/json"))
                .to("http://cibseven:8080/engine-rest/message?throwExceptionOnFailure=true");

        // send a list of offers
        from("jms:queue:finalOffer").routeId("finalOffer")
                .convertBodyTo(String.class)
                .log("The customer was sent the best offer regarding their request.")
                .unmarshal().json()
                .log("Offer: ${body}")
                .end();

        // send an abort message
        from("jms:queue:abort").routeId("abort")
                .convertBodyTo(String.class)
                .log("Error: ${body}");
    }

    // KI Generiert
    private <N extends Number> void registerNumberConverter(Class<N> targetType, Function<String, N> parser) {
        getContext().getTypeConverterRegistry().addTypeConverter(
                targetType,
                String.class,
                new TypeConverterSupport() {
                    @Override
                    public <T> T convertTo(Class<T> type, Exchange exchange, Object value) {
                        if (value == null) return null;
                        if (type == targetType) {
                            return type.cast(parser.apply(value.toString().trim()));
                        }
                        return null;
                    }
                }
        );
    }
}
