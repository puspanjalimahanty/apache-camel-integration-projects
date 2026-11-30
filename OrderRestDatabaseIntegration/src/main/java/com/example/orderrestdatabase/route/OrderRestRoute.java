package com.example.orderrestdatabase.route;

import java.util.List;
import java.util.Set;

import org.apache.camel.Exchange;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.model.rest.RestBindingMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.example.orderrestdatabase.dto.ApiErrorResponse;
import com.example.orderrestdatabase.dto.OrderRequest;
import com.example.orderrestdatabase.dto.OrderResponse;
import com.example.orderrestdatabase.entity.Order;
import com.example.orderrestdatabase.exception.DuplicateOrderException;
import com.example.orderrestdatabase.exception.OrderNotFoundException;
import com.example.orderrestdatabase.service.OrderService;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Component
public class OrderRestRoute extends RouteBuilder {

    private final OrderService orderService;
    private final Validator validator;
    
    private static final Logger log =
            LoggerFactory.getLogger(OrderRestRoute.class);

    public OrderRestRoute(
            OrderService orderService,
            Validator validator) {

        this.orderService = orderService;
        this.validator = validator;
    }

    @Override
    public void configure() {

        // ==========================================
        // EXCEPTION HANDLING
        // ==========================================

        // Duplicate order
        onException(DuplicateOrderException.class)
            .handled(true)
            .log(LoggingLevel.WARN, "Duplicate order rejected")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(409))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .process(exchange -> {

                Exception ex = exchange.getProperty(
                    Exchange.EXCEPTION_CAUGHT, Exception.class);

                exchange.getMessage().setBody(
                    new ApiErrorResponse(
                        409,
                        "Conflict",
                        ex.getMessage()
                    )
                );
            })
            .marshal().json(JsonLibrary.Jackson);

        // Database constraint violation
        onException(DataIntegrityViolationException.class)
            .handled(true)
            .log(LoggingLevel.WARN, "Database constraint violation")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(409))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .process(exchange -> {

                exchange.getMessage().setBody(
                    new ApiErrorResponse(
                        409,
                        "Conflict",
                        "The order conflicts with an existing database record."
                    )
                );
            })
            .marshal().json(JsonLibrary.Jackson);

        // Order not found
        onException(OrderNotFoundException.class)
            .handled(true)
            .log(LoggingLevel.WARN, "Requested order not found")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(404))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .process(exchange -> {

                Exception ex = exchange.getProperty(
                    Exchange.EXCEPTION_CAUGHT, Exception.class);

                exchange.getMessage().setBody(
                    new ApiErrorResponse(
                        404,
                        "Not Found",
                        ex.getMessage()
                    )
                );
            })
            .marshal().json(JsonLibrary.Jackson);

        // Invalid request or invalid order ID
        onException(IllegalArgumentException.class)
            .handled(true)
            .log(LoggingLevel.WARN, "Invalid request: ${exception.message}")
            .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(400))
            .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
            .process(exchange -> {

                Exception ex = exchange.getProperty(
                    Exchange.EXCEPTION_CAUGHT, Exception.class);

                exchange.getMessage().setBody(
                    new ApiErrorResponse(
                        400,
                        "Bad Request",
                        ex.getMessage()
                    )
                );
            })
            .marshal().json(JsonLibrary.Jackson);

        // Unexpected errors
        onException(Exception.class)
        .handled(true)
        .log(LoggingLevel.ERROR, "Unexpected order processing error")
        .process(exchange -> {

            Exception ex = exchange.getProperty(
                Exchange.EXCEPTION_CAUGHT, Exception.class);

            log.error("COMPLETE ORDER API EXCEPTION:", ex);

            exchange.getMessage().setHeader(
                Exchange.HTTP_RESPONSE_CODE, 500);

            exchange.getMessage().setHeader(
                Exchange.CONTENT_TYPE, "application/json");

            exchange.getMessage().setBody(
                new ApiErrorResponse(
                    500,
                    "Internal Server Error",
                    "An unexpected error occurred while processing the request."
                )
            );
        })
        .marshal().json(JsonLibrary.Jackson);
       

        // ==========================================
        // REST CONFIGURATION
        // ==========================================

        restConfiguration()
            .component("platform-http")
            .bindingMode(RestBindingMode.json);

        // REST endpoints
        rest("/api/orders")
            .post()
                .type(OrderRequest.class)
                .to("direct:create-order")
            .get()
                .to("direct:get-all-orders")
            .get("/{id}")
                .to("direct:get-order-by-id");


        // ==========================================
        // POST: CREATE ORDER
        // ==========================================

        from("direct:create-order")
            .routeId("create-order-route")

            .log(LoggingLevel.INFO, "Received order request")

            // Step 1: Validate incoming request
            .process(exchange -> {

                OrderRequest request =
                    exchange.getMessage().getBody(OrderRequest.class);

                if (request == null) {
                    throw new IllegalArgumentException(
                        "Request body is required");
                }

                Set<ConstraintViolation<OrderRequest>> violations =
                    validator.validate(request);

                // Reject request if validation errors exist
                if (!violations.isEmpty()) {

                    String message = violations.stream()
                        .map(v -> v.getPropertyPath()
                            + ": " + v.getMessage())
                        .sorted()
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("Invalid order request");

                    log.warn("Order validation failed: {}", message);

                    throw new IllegalArgumentException(message);
                }

                log.info("Order request validation successful");

                // Step 2: Convert validated DTO into entity
                Order order = new Order();

                order.setOrderNumber(request.getOrderNumber().trim());
                order.setCustomerName(request.getCustomerName().trim());
                order.setProductName(request.getProductName().trim());
                order.setQuantity(request.getQuantity());
                order.setUnitPrice(request.getUnitPrice());

                exchange.getMessage().setBody(order);
            })

         // Step 3: Save order
            .bean(orderService, "createOrder")

            .log(LoggingLevel.INFO,
                "Order saved successfully. Preparing API response.")

            // Step 4: Convert saved entity into response DTO
            .process(exchange -> {

                Order savedOrder =
                    exchange.getMessage().getBody(Order.class);

                log.info("Saved order ID: {}", savedOrder.getId());

                OrderResponse response = new OrderResponse(
                    savedOrder.getId(),
                    savedOrder.getOrderNumber(),
                    savedOrder.getCustomerName(),
                    savedOrder.getProductName(),
                    savedOrder.getQuantity(),
                    savedOrder.getUnitPrice(),
                    savedOrder.getCreatedAt()
                );

                exchange.getMessage().setHeader(
                    Exchange.HTTP_RESPONSE_CODE, 201);

                exchange.getMessage().setHeader(
                    Exchange.CONTENT_TYPE, "application/json");

                exchange.getMessage().setBody(response);

                log.info("OrderResponse created successfully: {}", response.getOrderNumber());
            })

            .log(LoggingLevel.INFO, "Starting JSON response serialization")

            // Step 5: Convert response into JSON
            .marshal().json(JsonLibrary.Jackson);

            
        // ==========================================
        // GET: FETCH ALL ORDERS
        // ==========================================

        from("direct:get-all-orders")
            .routeId("get-all-orders-route")

            .log(LoggingLevel.INFO, "Fetching all orders")

            .bean(orderService, "getAllOrders")

            .process(exchange -> {

                List<?> orders =
                    exchange.getMessage().getBody(List.class);

                List<OrderResponse> responses = orders.stream()
                    .map(item -> toOrderResponse((Order) item))
                    .toList();

                exchange.getMessage().setBody(responses);
            })

            .marshal().json(JsonLibrary.Jackson);


        // ==========================================
        // GET: FETCH ORDER BY ID
        // ==========================================

        from("direct:get-order-by-id")
            .routeId("get-order-by-id-route")

            .process(exchange -> {

                String id = exchange.getMessage()
                    .getHeader("id", String.class);

                try {

                    long orderId = Long.parseLong(id);

                    if (orderId <= 0) {
                        throw new IllegalArgumentException(
                            "Order ID must be a positive number");
                    }

                    exchange.getMessage().setBody(orderId);

                } catch (NumberFormatException ex) {

                    throw new IllegalArgumentException(
                        "Order ID must be a valid positive number");
                }
            })

            .bean(orderService, "getOrderById")

            .process(exchange -> {

                Order order =
                    exchange.getMessage().getBody(Order.class);

                exchange.getMessage().setBody(
                    toOrderResponse(order));
            })

            .marshal().json(JsonLibrary.Jackson);
    }


    // ==========================================
    // COMMON RESPONSE MAPPING
    // ==========================================

    private OrderResponse toOrderResponse(Order order) {

        return new OrderResponse(
            order.getId(),
            order.getOrderNumber(),
            order.getCustomerName(),
            order.getProductName(),
            order.getQuantity(),
            order.getUnitPrice(),
            order.getCreatedAt()
        );
    }
}
