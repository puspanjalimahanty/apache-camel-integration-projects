package com.example.multichannelorderintegration.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class OrderTrackingResponse {

    private String orderId;
    private String sourceChannel;
    private BigDecimal totalAmount;
    private String inventoryStatus;
    private String paymentStatus;
    private String finalStatus;
    private boolean finalEventPublished;
    private Instant updatedAt;

    public OrderTrackingResponse() {
    }

    public OrderTrackingResponse(
            String orderId,
            String sourceChannel,
            BigDecimal totalAmount,
            String inventoryStatus,
            String paymentStatus,
            String finalStatus,
            boolean finalEventPublished,
            Instant updatedAt) {

        this.orderId = orderId;
        this.sourceChannel = sourceChannel;
        this.totalAmount = totalAmount;
        this.inventoryStatus = inventoryStatus;
        this.paymentStatus = paymentStatus;
        this.finalStatus = finalStatus;
        this.finalEventPublished = finalEventPublished;
        this.updatedAt = updatedAt;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSourceChannel() {
        return sourceChannel;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getInventoryStatus() {
        return inventoryStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getFinalStatus() {
        return finalStatus;
    }

    public boolean isFinalEventPublished() {
        return finalEventPublished;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
