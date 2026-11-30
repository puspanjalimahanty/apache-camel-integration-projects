package com.example.multichannelorderintegration.route;

import java.time.Instant;

import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.CanonicalOrder;
import com.example.multichannelorderintegration.dto.OrderRequest;
import com.example.multichannelorderintegration.dto.OrderResponse;

@Component
public class OrderRestIngestionRoute extends RouteBuilder {

    @Override
    public void configure() {

        restConfiguration()
            .component("platform-http")
            .bindingMode(RestBindingMode.json);

        rest("/api/orders")
            .post()
            .type(OrderRequest.class)
            .outType(OrderResponse.class)
            .to("direct:accept-rest-order");

        from("direct:accept-rest-order")
            .routeId("rest-order-ingestion-route")

            .process(exchange -> {

                OrderRequest request =
                    exchange.getIn().getBody(OrderRequest.class);

                CanonicalOrder order = new CanonicalOrder();

                order.setOrderId(request.getOrderId());
                order.setCustomerName(request.getCustomerName());
                order.setCustomerEmail(request.getCustomerEmail());
                order.setProductCode(request.getProductCode());
                order.setQuantity(request.getQuantity());
                order.setSourceChannel("REST");
                order.setReceivedAt(Instant.now());

                exchange.getMessage().setBody(order);
            })

            .to("direct:process-order")

            .process(exchange -> {

                CanonicalOrder order =
                    exchange.getIn().getBody(CanonicalOrder.class);

                exchange.getMessage().setBody(
                    new OrderResponse(
                        order.getOrderId(),
                        order.getSourceChannel(),
                        "Order received and saved successfully"
                    )
                );

                exchange.getMessage().setHeader(
                    Exchange.HTTP_RESPONSE_CODE, 201
                );
            });
    }
}
