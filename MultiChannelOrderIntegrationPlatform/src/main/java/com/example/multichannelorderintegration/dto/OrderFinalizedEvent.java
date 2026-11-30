package com.example.multichannelorderintegration.dto;

import java.math.BigDecimal;

public class OrderFinalizedEvent {

    private String orderId;
    private String inventoryStatus;
    private String paymentStatus;
    private String finalStatus;
    private BigDecimal totalAmount;

    public OrderFinalizedEvent() {
    }

    public OrderFinalizedEvent(
            String orderId,
            String inventoryStatus,
            String paymentStatus,
            String finalStatus,
            BigDecimal totalAmount) {

        this.orderId = orderId;
        this.inventoryStatus = inventoryStatus;
        this.paymentStatus = paymentStatus;
        this.finalStatus = finalStatus;
        this.totalAmount = totalAmount;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getInventoryStatus() {
        return inventoryStatus;
    }

    public void setInventoryStatus(String inventoryStatus) {
        this.inventoryStatus = inventoryStatus;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getFinalStatus() {
        return finalStatus;
    }

    public void setFinalStatus(String finalStatus) {
        this.finalStatus = finalStatus;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
