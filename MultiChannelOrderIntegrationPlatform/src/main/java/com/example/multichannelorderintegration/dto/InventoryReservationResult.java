package com.example.multichannelorderintegration.dto;

public class InventoryReservationResult {

    private String orderId;
    private String productCode;
    private Integer quantity;
    private String reservationStatus;
    private String reason;

    public InventoryReservationResult() {
    }

    public InventoryReservationResult(
            String orderId,
            String productCode,
            Integer quantity,
            String reservationStatus,
            String reason) {

        this.orderId = orderId;
        this.productCode = productCode;
        this.quantity = quantity;
        this.reservationStatus = reservationStatus;
        this.reason = reason;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getProductCode() {
        return productCode;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getReservationStatus() {
        return reservationStatus;
    }

    public String getReason() {
        return reason;
    }
}
