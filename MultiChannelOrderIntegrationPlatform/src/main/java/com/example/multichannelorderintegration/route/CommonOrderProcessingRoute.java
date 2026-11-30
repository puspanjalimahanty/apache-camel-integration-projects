package com.example.multichannelorderintegration.route;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.CanonicalOrder;
import com.example.multichannelorderintegration.dto.OrderCreatedEvent;
import com.example.multichannelorderintegration.processor.CanonicalOrderValidationProcessor;
import com.example.multichannelorderintegration.service.OrderPersistenceService;
import com.example.multichannelorderintegration.service.ProductPricingService;

@Component
public class CommonOrderProcessingRoute extends RouteBuilder {

    private final CanonicalOrderValidationProcessor validationProcessor;
    private final ProductPricingService productPricingService;
    private final OrderPersistenceService persistenceService;

    public CommonOrderProcessingRoute(
            CanonicalOrderValidationProcessor validationProcessor,
            ProductPricingService productPricingService,
            OrderPersistenceService persistenceService) {

        this.validationProcessor = validationProcessor;
        this.productPricingService = productPricingService;
        this.persistenceService = persistenceService;
    }

    @Override
    public void configure() {

        from("direct:process-order")
            .routeId("common-order-processing-route")

            .process(validationProcessor)

            .bean(productPricingService, "calculateOrderAmount")

            .bean(persistenceService, "saveOrder")

            .log("Order saved successfully: ${body.orderId}")
            

            .process(exchange -> {
                CanonicalOrder order =
                    exchange.getIn().getBody(CanonicalOrder.class);

                exchange.setProperty("canonicalOrder", order);

                exchange.getIn().setBody(
                    new OrderCreatedEvent(order));
            })

            .marshal().json(JsonLibrary.Jackson)

            .to("kafka:order-created-events"
                + "?brokers={{kafka.bootstrap-servers}}")

            .setBody(exchangeProperty("canonicalOrder"))

            .log("Order-created event published to Kafka");
    }
}
