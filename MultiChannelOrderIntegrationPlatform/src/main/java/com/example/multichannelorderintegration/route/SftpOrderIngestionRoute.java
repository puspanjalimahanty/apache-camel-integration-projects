package com.example.multichannelorderintegration.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.processor.CsvOrderProcessor;

@Component
public class SftpOrderIngestionRoute extends RouteBuilder {

    private final CsvOrderProcessor csvOrderProcessor;

    public SftpOrderIngestionRoute(CsvOrderProcessor csvOrderProcessor) {
        this.csvOrderProcessor = csvOrderProcessor;
    }

    @Override
    public void configure() {

        from("sftp://{{sftp.client.host}}:{{sftp.client.port}}/incoming"
                + "?username={{sftp.client.username}}"
                + "&password={{sftp.client.password}}"
                + "&binary=true"
                + "&delay=5000"
                + "&move=../processed/${file:name}"
                + "&moveFailed=../error/${file:name}"
                + "&readLock=changed")
            .routeId("sftp-order-ingestion-route")

            .log("Received SFTP order file: ${header.CamelFileName}")
            
            .setProperty("sourceChannel", constant("SFTP"))

            .process(csvOrderProcessor)

            .split(body())
            .to("direct:process-order")
        .end();
    }
}
