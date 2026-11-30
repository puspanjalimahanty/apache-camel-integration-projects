package com.example.multichannelorderintegration.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class FinalOrderNotificationBridgeRoute extends RouteBuilder {

    @Override
    public void configure() {

        from("kafka:order-finalized-events"
                + "?brokers={{kafka.bootstrap-servers}}"
                + "&groupId=notification-bridge-group"
                + "&autoOffsetReset=earliest")

            .routeId("final-order-notification-bridge-route")

            .log("Received finalized order event: ${body}")

            .to("jms:queue:notification-queue")

            .log("Finalized order event forwarded to ActiveMQ notification queue");
    }
}
