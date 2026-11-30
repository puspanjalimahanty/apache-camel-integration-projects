package com.example.multichannelorderintegration.controller;

import org.apache.camel.ProducerTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.multichannelorderintegration.dto.PaymentRequest;
import com.example.multichannelorderintegration.dto.PaymentResult;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final ProducerTemplate producerTemplate;

    public PaymentController(ProducerTemplate producerTemplate) {
        this.producerTemplate = producerTemplate;
    }

    @PostMapping
    public ResponseEntity<PaymentResult> processPayment(
            @Valid @RequestBody PaymentRequest request) {

        PaymentResult result = producerTemplate.requestBody(
                "direct:process-payment",
                request,
                PaymentResult.class);

        return ResponseEntity.ok(result);
    }
}
