package com.example.kafkadb.route;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.example.kafkadb.dto.OrderMessage;
import com.example.kafkadb.service.OrderService;

@Component
public class KafkaOrderConsumerRoute extends RouteBuilder {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaOrderConsumerRoute.class);

    private final OrderService orderService;

    public KafkaOrderConsumerRoute(OrderService orderService) {
        this.orderService = orderService;
    }

    @Override
    public void configure() {

        errorHandler(
            deadLetterChannel(
                "kafka:orders.DLQ?brokers={{camel.component.kafka.brokers}}")
                .maximumRedeliveries(3)
                .redeliveryDelay(2000)
                .useOriginalMessage()
                .onPrepareFailure(exchange -> {

                    Exception exception = exchange.getProperty(
                            Exchange.EXCEPTION_CAUGHT,
                            Exception.class
                    );

                    if (exception != null) {
                        log.error(
                            "ORDER PROCESSING FAILED. Original exception:",
                            exception
                        );
                    }
                })
        );

        from("kafka:{{app.kafka.topic}}"
                + "?brokers={{camel.component.kafka.brokers}}"
                + "&groupId=order-database-consumer"
                + "&autoOffsetReset=earliest")

            .routeId("kafka-order-database-consumer")

            .log("Received order message from Kafka: ${body}")

            .unmarshal()
                .json(JsonLibrary.Jackson, OrderMessage.class)

            .log("JSON successfully converted into OrderMessage")

            .bean(orderService, "saveOrder")

            .log("Order processing completed");
    }
}
