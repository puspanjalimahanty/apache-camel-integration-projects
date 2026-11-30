package com.example.multichannelorderintegration.dto;

public class OrderResponse {

    private String orderId;
    private String sourceChannel;
    private String message;

    public OrderResponse() {
    }

    public OrderResponse(String orderId, String sourceChannel, String message) {
        this.orderId = orderId;
        this.sourceChannel = sourceChannel;
        this.message = message;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSourceChannel() {
        return sourceChannel;
    }

    public String getMessage() {
        return message;
    }
}
