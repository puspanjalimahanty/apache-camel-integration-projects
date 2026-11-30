package com.example.multichannelorderintegration.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.processor.CsvOrderProcessor;

@Component
public class OrderFileIngestionRoute extends RouteBuilder {

    private final CsvOrderProcessor csvOrderProcessor;

    public OrderFileIngestionRoute(CsvOrderProcessor csvOrderProcessor) {
        this.csvOrderProcessor = csvOrderProcessor;
    }

    @Override
    public void configure() {

        from("file:{{orders.file.incoming}}"
                + "?include=.*\\.csv"
                + "&initialDelay=1000"
                + "&delay=5000"
                + "&move=../processed/${file:name}"
                + "&moveFailed=../error/${file:name}")
            .routeId("csv-order-ingestion-route")

            .log("Received CSV file: ${header.CamelFileName}")

            .process(csvOrderProcessor)

            .split(body())
            .to("direct:process-order")
        .end();
    }
}

