package com.example.multichannelorderintegration.route;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.OrderCreatedEvent;
import com.example.multichannelorderintegration.service.IntegrationErrorService;
import com.example.multichannelorderintegration.service.InventoryService;

@Component
public class InventoryKafkaConsumerRoute extends RouteBuilder {

    private final InventoryService inventoryService;
    private final IntegrationErrorService errorService;

    public InventoryKafkaConsumerRoute(
            InventoryService inventoryService,
            IntegrationErrorService errorService) {
        this.inventoryService = inventoryService;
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
                        "INVENTORY",
                        exchange.getFromRouteId(),
                        exception,
                        exchange.getIn().getBody(String.class));
            })

            .setHeader("failureReason",
                    simple("${exception.message}"))

            .to("kafka:inventory-dlq"
                    + "?brokers={{kafka.bootstrap-servers}}")

            .log("Inventory failure recorded and message sent to inventory-dlq");

        from("kafka:order-created-events"
                + "?brokers={{kafka.bootstrap-servers}}"
                + "&groupId=inventory-service-group"
                + "&autoOffsetReset=earliest")

            .routeId("inventory-kafka-consumer-route")

            .unmarshal().json(
                    JsonLibrary.Jackson,
                    OrderCreatedEvent.class)

            .bean(inventoryService, "reserveInventory")

            .log("Inventory result: ${body.orderId} "
                    + "- ${body.reservationStatus}")

            .marshal().json(JsonLibrary.Jackson)

            .to("kafka:inventory-reservation-events"
                    + "?brokers={{kafka.bootstrap-servers}}");
    }
}
