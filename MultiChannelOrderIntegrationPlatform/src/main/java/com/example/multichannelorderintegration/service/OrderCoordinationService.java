package com.example.multichannelorderintegration.service;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.multichannelorderintegration.dto.InventoryReservationResult;
import com.example.multichannelorderintegration.dto.OrderFinalizedEvent;
import com.example.multichannelorderintegration.dto.PaymentResult;
import com.example.multichannelorderintegration.entity.OrderProcessingStatus;
import com.example.multichannelorderintegration.repository.OrderProcessingStatusRepository;

@Service
public class OrderCoordinationService {

    private final OrderProcessingStatusRepository repository;

    public OrderCoordinationService(
            OrderProcessingStatusRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrderFinalizedEvent processInventoryResult(
            InventoryReservationResult result) {

        OrderProcessingStatus status = getOrCreate(result.getOrderId());

        status.setInventoryStatus(result.getReservationStatus());

        return updateAndBuildFinalEvent(status);
    }

    @Transactional
    public OrderFinalizedEvent processPaymentResult(
            PaymentResult result) {

        OrderProcessingStatus status = getOrCreate(result.getOrderId());

        status.setPaymentStatus(result.getPaymentStatus());
        status.setTotalAmount(result.getAmount());

        return updateAndBuildFinalEvent(status);
    }

    private OrderProcessingStatus getOrCreate(String orderId) {

        return repository.findByOrderId(orderId)
                .orElseGet(() -> {
                    OrderProcessingStatus status =
                            new OrderProcessingStatus();
                    status.setOrderId(orderId);
                    return status;
                });
    }

    private OrderFinalizedEvent updateAndBuildFinalEvent(
            OrderProcessingStatus status) {

        if (status.isFinalEventPublished()) {
            return null;
        }

        status.setUpdatedAt(Instant.now());

        String inventoryStatus = status.getInventoryStatus();
        String paymentStatus = status.getPaymentStatus();

        // Reject immediately when inventory is unavailable.
        if (inventoryStatus != null
                && !"RESERVED".equalsIgnoreCase(inventoryStatus)) {

            status.setFinalStatus("REJECTED");

        }
        // Reject when payment fails.
        else if ("FAILED".equalsIgnoreCase(paymentStatus)) {

            status.setFinalStatus("REJECTED");

        }
        // Confirm only when both conditions succeed.
        else if ("RESERVED".equalsIgnoreCase(inventoryStatus)
                && "SUCCESS".equalsIgnoreCase(paymentStatus)) {

            status.setFinalStatus("CONFIRMED");

        }
        // Wait for the remaining result.
        else {

            repository.save(status);
            return null;
        }

        status.setFinalEventPublished(true);
        repository.save(status);

        return new OrderFinalizedEvent(
                status.getOrderId(),
                status.getInventoryStatus(),
                status.getPaymentStatus(),
                status.getFinalStatus(),
                status.getTotalAmount());
    }
}
