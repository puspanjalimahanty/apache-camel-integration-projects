package com.example.multichannelorderintegration.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.multichannelorderintegration.dto.InventoryReservationResult;
import com.example.multichannelorderintegration.dto.OrderCreatedEvent;
import com.example.multichannelorderintegration.entity.InventoryReservation;
import com.example.multichannelorderintegration.entity.InventoryStock;
import com.example.multichannelorderintegration.repository.InventoryReservationRepository;
import com.example.multichannelorderintegration.repository.InventoryStockRepository;

@Service
public class InventoryService {

    private final InventoryStockRepository stockRepository;
    private final InventoryReservationRepository reservationRepository;

    public InventoryService(
            InventoryStockRepository stockRepository,
            InventoryReservationRepository reservationRepository) {

        this.stockRepository = stockRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public InventoryReservationResult reserveInventory(
            OrderCreatedEvent event) {

        // Prevent duplicate stock deduction
        var existing = reservationRepository.findByOrderId(
                event.getOrderId());

        if (existing.isPresent()) {
            return toResult(existing.get());
        }

        InventoryReservation reservation = new InventoryReservation();

        reservation.setOrderId(event.getOrderId());
        reservation.setProductCode(event.getProductCode());
        reservation.setRequestedQuantity(event.getQuantity());

        var stockOptional = stockRepository.findWithLockByProductCode(
                event.getProductCode());

        if (stockOptional.isEmpty()) {

            reservation.setReservationStatus("REJECTED");
            reservation.setReason("Product not found in inventory");

        } else {

            InventoryStock stock = stockOptional.get();

            if (stock.getAvailableQuantity() < event.getQuantity()) {

                reservation.setReservationStatus("REJECTED");
                reservation.setReason("Insufficient inventory stock");

            } else {

                stock.setAvailableQuantity(
                        stock.getAvailableQuantity() - event.getQuantity());

                stockRepository.save(stock);

                reservation.setReservationStatus("RESERVED");
                reservation.setReason("Inventory reserved successfully");
            }
        }

        reservationRepository.save(reservation);

        return toResult(reservation);
    }

    @Transactional
    public void releaseInventory(String orderId) {

        var reservationOptional = reservationRepository.findByOrderId(orderId);

        if (reservationOptional.isEmpty()) {
            return;
        }

        InventoryReservation reservation = reservationOptional.get();

        // Release only an active reservation
        if (!"RESERVED".equalsIgnoreCase(
                reservation.getReservationStatus())) {
            return;
        }

        var stockOptional = stockRepository.findWithLockByProductCode(
                reservation.getProductCode());

        if (stockOptional.isEmpty()) {
            throw new IllegalStateException(
                    "Inventory stock not found while releasing order: " + orderId);
        }

        InventoryStock stock = stockOptional.get();

        stock.setAvailableQuantity(
                stock.getAvailableQuantity()
                        + reservation.getRequestedQuantity());

        stockRepository.save(stock);

        reservation.setReservationStatus("RELEASED");
        reservation.setReason("Inventory released because payment failed");

        reservationRepository.save(reservation);
    }
    

@Transactional(readOnly = true)
public boolean isInventoryReserved(String orderId) {

    return reservationRepository.findByOrderId(orderId)
            .map(reservation ->
                    "RESERVED".equalsIgnoreCase(
                            reservation.getReservationStatus()))
            .orElse(false);
}


    private InventoryReservationResult toResult(
            InventoryReservation reservation) {

        return new InventoryReservationResult(
                reservation.getOrderId(),
                reservation.getProductCode(),
                reservation.getRequestedQuantity(),
                reservation.getReservationStatus(),
                reservation.getReason());
    }
}
