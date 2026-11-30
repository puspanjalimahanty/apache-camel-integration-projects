package com.example.multichannelorderintegration.route;

import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.processor.Edi850OrderProcessor;

@Component
public class EdiOrderIngestionRoute extends RouteBuilder {

    private final Edi850OrderProcessor edi850OrderProcessor;

    public EdiOrderIngestionRoute(
            Edi850OrderProcessor edi850OrderProcessor) {

        this.edi850OrderProcessor = edi850OrderProcessor;
    }
    
@Override
public void configure() {

    from("file:{{edi.file.incoming}}"
            + "?include=.*\\.edi"
            + "&initialDelay=1000"
            + "&delay=5000"
            + "&move=../processed/${file:name}"
            + "&moveFailed=../error/${file:name}")

        .routeId("edi-850-order-ingestion-route")

        .log("Received EDI 850 file: ${header.CamelFileName}")

        .process(edi850OrderProcessor)

        .to("direct:process-order");
}

}
