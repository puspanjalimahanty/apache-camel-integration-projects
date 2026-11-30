package com.example.multichannelorderintegration.dto;

import java.math.BigDecimal;

public class OrderCreatedEvent {

    private String orderId;
    private String customerName;
    private String customerEmail;
    private String productCode;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String sourceChannel;

    // Required by Jackson for JSON deserialization
    public OrderCreatedEvent() {
    }

    public OrderCreatedEvent(CanonicalOrder order) {
        this.orderId = order.getOrderId();
        this.customerName = order.getCustomerName();
        this.customerEmail = order.getCustomerEmail();
        this.productCode = order.getProductCode();
        this.quantity = order.getQuantity();
        this.unitPrice = order.getUnitPrice();
        this.totalAmount = order.getTotalAmount();
        this.sourceChannel = order.getSourceChannel();
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getProductCode() {
        return productCode;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getSourceChannel() {
        return sourceChannel;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setSourceChannel(String sourceChannel) {
        this.sourceChannel = sourceChannel;
    }
}
