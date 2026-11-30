package com.example.multichannelorderintegration.processor;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.CanonicalOrder;

@Component
public class CsvOrderProcessor implements Processor {

    @Override
    public void process(Exchange exchange) throws IOException {

        String content = exchange.getIn().getBody(String.class);

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .build();

        List<CanonicalOrder> orders = new ArrayList<>();

        try (CSVParser parser = CSVParser.parse(content, format)) {

            if (parser.getHeaderMap() == null ||
                !parser.getHeaderMap().keySet().containsAll(
                    List.of("orderId", "customerName",
                            "customerEmail", "productCode", "quantity"))) {

                throw new IllegalArgumentException(
                    "CSV file contains missing or incorrect headers");
            }

            for (CSVRecord record : parser) {

                CanonicalOrder order = new CanonicalOrder();

                order.setOrderId(record.get("orderId").trim());
                order.setCustomerName(record.get("customerName").trim());
                order.setCustomerEmail(record.get("customerEmail").trim());
                order.setProductCode(record.get("productCode").trim());
                order.setQuantity(
                    Integer.parseInt(record.get("quantity").trim()));

                String sourceChannel = exchange.getProperty(
                	    "sourceChannel", String.class
                	);

                	order.setSourceChannel(
                	    sourceChannel != null ? sourceChannel : "FILE"
                	);
                order.setReceivedAt(Instant.now());

                orders.add(order);
            }
        }

        if (orders.isEmpty()) {
            throw new IllegalArgumentException(
                "CSV file does not contain any orders");
        }

        exchange.getMessage().setBody(orders);
    }
}
