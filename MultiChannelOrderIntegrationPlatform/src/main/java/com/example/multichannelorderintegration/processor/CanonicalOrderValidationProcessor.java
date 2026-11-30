package com.example.multichannelorderintegration.processor;

import java.util.Set;
import java.util.StringJoiner;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

import com.example.multichannelorderintegration.dto.CanonicalOrder;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

@Component
public class CanonicalOrderValidationProcessor implements Processor {

    private final Validator validator;

    public CanonicalOrderValidationProcessor(Validator validator) {
        this.validator = validator;
    }

    @Override
    public void process(Exchange exchange) {

        CanonicalOrder order =
            exchange.getIn().getBody(CanonicalOrder.class);

        Set<ConstraintViolation<CanonicalOrder>> violations =
            validator.validate(order);

        if (!violations.isEmpty()) {

            StringJoiner errors = new StringJoiner(", ");

            for (ConstraintViolation<CanonicalOrder> violation
                    : violations) {

                errors.add(
                    violation.getPropertyPath() + ": "
                    + violation.getMessage()
                );
            }

            throw new IllegalArgumentException(
                "Order validation failed: " + errors
            );
        }
    }
}
