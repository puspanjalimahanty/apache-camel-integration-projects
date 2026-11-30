package com.example.multichannelorderintegration.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.multichannelorderintegration.dto.OrderTrackingResponse;
import com.example.multichannelorderintegration.service.OrderTrackingService;

@RestController
@RequestMapping("/api/orders")
public class OrderTrackingController {

    private final OrderTrackingService trackingService;

    public OrderTrackingController(
            OrderTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @GetMapping("/{orderId}/tracking")
    public ResponseEntity<OrderTrackingResponse> getOrderTracking(
            @PathVariable String orderId) {

        return trackingService.getOrderTracking(orderId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

