package com.example.multichannelorderintegration.route;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import com.example.multichannelorderintegration.service.IntegrationErrorService;
import com.example.multichannelorderintegration.service.PaymentService;

@Component
public class PaymentKafkaConsumerRoute extends RouteBuilder {

    private final PaymentService paymentService;
    private final IntegrationErrorService errorService;

    public PaymentKafkaConsumerRoute(
            PaymentService paymentService,
            IntegrationErrorService errorService) {

        this.paymentService = paymentService;
        this.errorService = errorService;
    }

    @Override
    public void configure() {

        // Business errors should propagate to the REST controller.
        onException(ResponseStatusException.class)
            .handled(false);

        // Handle genuine technical failures.
        onException(Exception.class)
            .maximumRedeliveries(3)
            .redeliveryDelay(2000)
            .useOriginalMessage()
            .handled(true)
            .process(exchange -> {

                Exception exception = exchange.getProperty(
                        Exchange.EXCEPTION_CAUGHT,
                        Exception.class);

                errorService.recordFailure(
                        "PAYMENT",
                        exchange.getFromRouteId(),
                        exception,
                        exchange.getIn().getBody(String.class));
            })
            .setHeader("failureReason",
                    simple("${exception.message}"))
            .to("kafka:payment-dlq"
                    + "?brokers={{kafka.bootstrap-servers}}")
            .log("Payment failure recorded and message sent to payment-dlq");

        // Customer-triggered payment processing.
        

from("direct:process-payment")
    .routeId("customer-payment-processing-route")
    .bean(paymentService, "processCustomerPayment")

    // Preserve the PaymentResult for the REST response.
    .process(exchange ->
        exchange.setProperty(
            "paymentResult",
            exchange.getMessage().getBody()))

    .log("Payment result: ${body.orderId} "
            + "- ${body.paymentStatus}")

    // Publish the result to Kafka.
    .marshal().json(JsonLibrary.Jackson)
    .to("kafka:payment-result-events"
            + "?brokers={{kafka.bootstrap-servers}}")

    // Restore the original object for PaymentController.
    .process(exchange ->
        exchange.getMessage().setBody(
            exchange.getProperty("paymentResult")));

       
    }
}
