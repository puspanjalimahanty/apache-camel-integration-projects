package com.example.multichannelorderintegration.dto;

import java.math.BigDecimal;

public class PaymentResult {

    private String orderId;
    private BigDecimal amount;
    private String paymentStatus;
    private String reason;

    public PaymentResult() {
    }

    public PaymentResult(
            String orderId,
            BigDecimal amount,
            String paymentStatus,
            String reason) {

        this.orderId = orderId;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.reason = reason;
    }

    public String getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
