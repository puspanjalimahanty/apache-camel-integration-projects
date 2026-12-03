package com.example.ordernotification.route;

import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.ordernotification.dto.OrderNotificationEvent;
import com.example.ordernotification.exception.DuplicateNotificationException;
import com.example.ordernotification.exception.InvalidNotificationException;
import com.example.ordernotification.model.Notification;
import com.example.ordernotification.service.EmailService;
import com.example.ordernotification.service.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;

@Component
public class OrderNotificationRoute extends RouteBuilder {

    private final NotificationService notificationService;
    private final EmailService emailService;

    public OrderNotificationRoute(
            NotificationService notificationService,
            EmailService emailService) {

        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    @Override
    public void configure() {

        // 1. Handle invalid JSON and validation failures
        onException(
                InvalidNotificationException.class,
                JsonProcessingException.class)

            .maximumRedeliveries(0)
            .handled(true)
            .log(LoggingLevel.ERROR,
                    "Invalid notification. Moving to DLQ: ${exception.message}")
            .process(exchange -> {

                String rawMessage = exchange.getProperty(
                        "rawKafkaMessage", String.class);

                exchange.getMessage().setBody(rawMessage);
            })
            .to("file:dead-letter?fileName=invalid-${date:now:yyyyMMdd-HHmmssSSS}-${exchangeId}.json");


        // 2. Handle duplicate notifications without sending emails
        onException(DuplicateNotificationException.class)

            .maximumRedeliveries(0)
            .handled(true)
            .log(LoggingLevel.WARN,
                    "Duplicate notification ignored: ${exception.message}");


        // 3. Handle technical failures with retries
        onException(Exception.class)

            .maximumRedeliveries(3)
            .redeliveryDelay(2000)
            .useExponentialBackOff()
            .backOffMultiplier(2)
            .retryAttemptedLogLevel(LoggingLevel.WARN)

            .log("Notification processing failed. Retry attempt: ${header.CamelRedeliveryCounter}")

            .process(exchange -> {

                Notification notification =
                        exchange.getProperty("notification", Notification.class);

                if (notification != null) {
                    notificationService.markAsFailed(notification);
                }
            })

            .handled(true)
            .process(exchange -> {

                String rawMessage = exchange.getProperty(
                        "rawKafkaMessage", String.class);

                exchange.getMessage().setBody(rawMessage);
            })
            .to("file:dead-letter?fileName=technical-${date:now:yyyyMMdd-HHmmssSSS}-${exchangeId}.json");


        // 4. Consume messages from Kafka
        from("kafka:order-events?brokers={{camel.component.kafka.brokers}}&groupId=notification-service")

            .routeId("order-notification-consumer-route")

            // Preserve original Kafka message
            .setProperty("rawKafkaMessage", body())

            .log("Received order event: ${body}")

            // Convert JSON into Java DTO
            .unmarshal()
            .json(JsonLibrary.Jackson, OrderNotificationEvent.class)


            // 5. Validate all mandatory fields
            .process(exchange -> {

                OrderNotificationEvent event =
                        exchange.getMessage().getBody(
                                OrderNotificationEvent.class);

                if (event.getOrderId() == null
                        || event.getOrderId().isBlank()) {

                    throw new InvalidNotificationException(
                            "Order ID is required");
                }

                if (event.getCustomerName() == null
                        || event.getCustomerName().isBlank()) {

                    throw new InvalidNotificationException(
                            "Customer name is required");
                }

                if (event.getCustomerEmail() == null
                        || event.getCustomerEmail().isBlank()) {

                    throw new InvalidNotificationException(
                            "Customer email is required");
                }

                if (!event.getCustomerEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

                    throw new InvalidNotificationException(
                            "Invalid customer email format");
                }

                if (event.getEventType() == null
                        || event.getEventType().isBlank()) {

                    throw new InvalidNotificationException(
                            "Event type is required");
                }

                if (event.getMessage() == null
                        || event.getMessage().isBlank()) {

                    throw new InvalidNotificationException(
                            "Notification message is required");
                }

                // Normalize values before persistence
                event.setOrderId(event.getOrderId().trim());
                event.setCustomerName(event.getCustomerName().trim());
                event.setCustomerEmail(event.getCustomerEmail().trim());
                event.setEventType(event.getEventType().trim());
                event.setMessage(event.getMessage().trim());

                exchange.getMessage().setBody(event);

            })

            .log("Notification validation successful for Order: ${body.orderId}")


            // 6. Save notification after validation and duplicate check
            .process(exchange -> {

                OrderNotificationEvent event =
                        exchange.getMessage().getBody(
                                OrderNotificationEvent.class);

                Notification notification =
                        notificationService.saveNotification(event);

                exchange.setProperty("notification", notification);
            })


            // 7. Send email only after successful validation and persistence
            .process(exchange -> {

                OrderNotificationEvent event =
                        exchange.getMessage().getBody(
                                OrderNotificationEvent.class);

                emailService.sendOrderNotification(event);
            })


            // 8. Update status after successful email
            .process(exchange -> {

                Notification notification =
                        exchange.getProperty(
                                "notification", Notification.class);

                notificationService.markAsSent(notification);
            })

            .log("Order notification email sent successfully");

    }
}
