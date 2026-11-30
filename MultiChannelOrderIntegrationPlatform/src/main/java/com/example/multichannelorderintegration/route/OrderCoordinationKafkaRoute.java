package com.example.multichannelorderintegration.route;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.InventoryReservationResult;
import com.example.multichannelorderintegration.dto.PaymentResult;
import com.example.multichannelorderintegration.service.IntegrationErrorService;
import com.example.multichannelorderintegration.service.OrderCoordinationService;

@Component
public class OrderCoordinationKafkaRoute extends RouteBuilder {

    private final OrderCoordinationService coordinationService;
    private final IntegrationErrorService errorService;

    public OrderCoordinationKafkaRoute(
            OrderCoordinationService coordinationService,
            IntegrationErrorService errorService) {
        this.coordinationService = coordinationService;
        this.errorService = errorService;
    }

    @Override
    public void configure() {

        onException(Exception.class)
            .maximumRedeliveries(3)
            .redeliveryDelay(2000)
            .useOriginalMessage()
            .handled(true)

            // Store technical failure in H2
            .process(exchange -> {
                Exception exception = exchange.getProperty(
                        Exchange.EXCEPTION_CAUGHT,
                        Exception.class);

                errorService.recordFailure(
                        "ORDER_COORDINATION",
                        exchange.getFromRouteId(),
                        exception,
                        exchange.getIn().getBody(String.class));
            })

            .setHeader("failureReason",
                    simple("${exception.message}"))

            .to("kafka:coordination-dlq"
                    + "?brokers={{kafka.bootstrap-servers}}")

            .log("Coordination failure recorded and message sent to coordination-dlq");

        // Inventory result consumer
        from("kafka:inventory-reservation-events"
                + "?brokers={{kafka.bootstrap-servers}}"
                + "&groupId=order-coordination-inventory-group"
                + "&autoOffsetReset=earliest")

            .routeId("order-coordination-inventory-route")

            .unmarshal().json(
                    JsonLibrary.Jackson,
                    InventoryReservationResult.class)

            .bean(coordinationService, "processInventoryResult")

            .choice()
                .when(body().isNotNull())
                    .marshal().json(JsonLibrary.Jackson)
                    .to("kafka:order-finalized-events"
                            + "?brokers={{kafka.bootstrap-servers}}")
                    .log("Order finalized after inventory result")
                .otherwise()
                    .log("Waiting for payment result")
            .end();

        // Payment result consumer
        from("kafka:payment-result-events"
                + "?brokers={{kafka.bootstrap-servers}}"
                + "&groupId=order-coordination-payment-group"
                + "&autoOffsetReset=earliest")

            .routeId("order-coordination-payment-route")

            .unmarshal().json(
                    JsonLibrary.Jackson,
                    PaymentResult.class)

            .bean(coordinationService, "processPaymentResult")

            .choice()
                .when(body().isNotNull())
                    .marshal().json(JsonLibrary.Jackson)
                    .to("kafka:order-finalized-events"
                            + "?brokers={{kafka.bootstrap-servers}}")
                    .log("Order finalized after payment result")
                .otherwise()
                    .log("Waiting for inventory result")
            .end();
    }
}
