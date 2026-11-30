package com.example.multichannelorderintegration.route;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.OrderFinalizedEvent;
import com.example.multichannelorderintegration.service.IntegrationErrorService;
import com.example.multichannelorderintegration.service.NotificationService;

@Component
public class NotificationConsumerRoute extends RouteBuilder {

    private final NotificationService notificationService;
    private final IntegrationErrorService errorService;

    public NotificationConsumerRoute(
            NotificationService notificationService,
            IntegrationErrorService errorService) {
        this.notificationService = notificationService;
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
                        "NOTIFICATION",
                        exchange.getFromRouteId(),
                        exception,
                        exchange.getIn().getBody(String.class));
            })

            .setHeader("failureReason",
                    simple("${exception.message}"))

            .to("jms:queue:notification-dlq")

            .log("Notification failure recorded and message sent to notification-dlq");

        from("jms:queue:notification-queue")
            .routeId("notification-consumer-route")

            .log("Received order notification event from ActiveMQ")

            .unmarshal().json(
                    JsonLibrary.Jackson,
                    OrderFinalizedEvent.class)

            .bean(notificationService, "sendOrderNotification")

            .log("Order notification email processed successfully");
    }
}
