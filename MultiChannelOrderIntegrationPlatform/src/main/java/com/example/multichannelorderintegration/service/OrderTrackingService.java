package com.example.multichannelorderintegration.service;

import java.time.Instant;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.multichannelorderintegration.dto.OrderTrackingResponse;
import com.example.multichannelorderintegration.entity.InboundOrder;
import com.example.multichannelorderintegration.entity.OrderProcessingStatus;
import com.example.multichannelorderintegration.repository.InboundOrderRepository;
import com.example.multichannelorderintegration.repository.InventoryReservationRepository;
import com.example.multichannelorderintegration.repository.OrderProcessingStatusRepository;

@Service
public class OrderTrackingService {

    private final InboundOrderRepository orderRepository;
    private final OrderProcessingStatusRepository statusRepository;
    private final InventoryReservationRepository reservationRepository;

    public OrderTrackingService(
            InboundOrderRepository orderRepository,
            OrderProcessingStatusRepository statusRepository,
            InventoryReservationRepository reservationRepository) {

        this.orderRepository = orderRepository;
        this.statusRepository = statusRepository;
        this.reservationRepository = reservationRepository;
    }

    public Optional<OrderTrackingResponse> getOrderTracking(
            String orderId) {

        Optional<InboundOrder> orderOptional =
                orderRepository.findByOrderId(orderId);

        if (orderOptional.isEmpty()) {
            return Optional.empty();
        }

        InboundOrder order = orderOptional.get();

        Optional<OrderProcessingStatus> statusOptional =
                statusRepository.findByOrderId(orderId);

        String inventoryStatus = reservationRepository
                .findByOrderId(orderId)
                .map(reservation -> reservation.getReservationStatus())
                .orElse("PENDING");

        String paymentStatus = "PENDING";
        String finalStatus = "PROCESSING";
        boolean finalEventPublished = false;

        Instant updatedAt = order.getReceivedAt();

        if (statusOptional.isPresent()) {

            OrderProcessingStatus status = statusOptional.get();

            paymentStatus = status.getPaymentStatus() != null
                    ? status.getPaymentStatus() : "PENDING";

            finalStatus = status.getFinalStatus() != null
                    ? status.getFinalStatus() : "PROCESSING";

            finalEventPublished = status.isFinalEventPublished();

            if (status.getUpdatedAt() != null) {
                updatedAt = status.getUpdatedAt();
            }
        }

        return Optional.of(new OrderTrackingResponse(
                order.getOrderId(),
                order.getSourceChannel(),
                order.getTotalAmount(),
                inventoryStatus,
                paymentStatus,
                finalStatus,
                finalEventPublished,
                updatedAt
        ));
    }
}
