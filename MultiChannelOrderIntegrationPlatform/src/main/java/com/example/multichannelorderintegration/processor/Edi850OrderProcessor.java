package com.example.multichannelorderintegration.processor;

import java.time.Instant;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.CanonicalOrder;

@Component
public class Edi850OrderProcessor implements Processor {

    @Override
    public void process(Exchange exchange) {

        String content = exchange.getIn().getBody(String.class);

        String orderId = null;
        String customerName = null;
        String customerEmail = null;
        String productCode = null;
        Integer quantity = null;

        String[] segments = content.trim().split("~");

        for (String segment : segments) {

            String[] elements = segment.trim().split("\\*", -1);

            if (elements.length == 0) {
                continue;
            }

            switch (elements[0]) {

                case "BEG":
                    if (elements.length > 3) {
                        orderId = elements[3].trim();
                    }
                    break;

                case "N1":
                    if (elements.length > 2 &&
                        "BY".equals(elements[1])) {
                        customerName = elements[2].trim();
                    }
                    break;

                case "PER":
                    for (int i = 1; i + 1 < elements.length; i++) {
                        if ("EM".equals(elements[i])) {
                            customerEmail = elements[i + 1].trim();
                            break;
                        }
                    }
                    break;

                case "PO1":
                    if (elements.length > 7) {

                        if (productCode != null) {
                            throw new IllegalArgumentException(
                                "Multiple PO1 lines are not supported yet");
                        }

                        quantity = Integer.parseInt(elements[2].trim());
                        productCode = elements[7].trim();
                    }
                    break;

                default:
                    break;
            }
        }

        if (orderId == null || orderId.isBlank()
                || customerName == null || customerName.isBlank()
                || customerEmail == null || customerEmail.isBlank()
                || productCode == null || productCode.isBlank()
                || quantity == null || quantity <= 0) {

            throw new IllegalArgumentException(
                "Invalid EDI 850 purchase order: mandatory details missing");
        }

        CanonicalOrder order = new CanonicalOrder();

        order.setOrderId(orderId);
        order.setCustomerName(customerName);
        order.setCustomerEmail(customerEmail);
        order.setProductCode(productCode);
        order.setQuantity(quantity);
        order.setSourceChannel("EDI");
        order.setReceivedAt(Instant.now());

        exchange.getMessage().setBody(order);
    }
}
