package com.example.multichannelorderintegration.service;

import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.multichannelorderintegration.dto.PaymentRequest;
import com.example.multichannelorderintegration.dto.PaymentResult;
import com.example.multichannelorderintegration.entity.InboundOrder;
import com.example.multichannelorderintegration.entity.PaymentTransaction;
import com.example.multichannelorderintegration.repository.InboundOrderRepository;
import com.example.multichannelorderintegration.repository.PaymentTransactionRepository;

@Service
public class PaymentService {

    private final InboundOrderRepository orderRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final InventoryService inventoryService;

    public PaymentService(
            InboundOrderRepository orderRepository,
            PaymentTransactionRepository paymentRepository,
            InventoryService inventoryService) {

        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.inventoryService = inventoryService;
    }
    @Transactional
    public PaymentResult processCustomerPayment(PaymentRequest request) {

        // Verify that the order exists
        InboundOrder order = orderRepository.findByOrderId(
                request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found: " + request.getOrderId()));

        BigDecimal actualAmount = order.getTotalAmount();
        BigDecimal customerAmount = request.getAmount();

        // Prevent duplicate successful payments
        PaymentTransaction transaction = paymentRepository
                .findByOrderId(request.getOrderId())
                .orElseGet(PaymentTransaction::new);

        if ("SUCCESS".equalsIgnoreCase(transaction.getPaymentStatus())) {
            return toResult(transaction);
        }

        transaction.setOrderId(request.getOrderId());
        transaction.setAmount(customerAmount);
        
        
        if (!inventoryService.isInventoryReserved(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Inventory is not reserved. Payment cannot be processed.");
        }

        if (actualAmount == null
                || customerAmount == null
                || actualAmount.compareTo(BigDecimal.ZERO) <= 0
                || customerAmount.compareTo(BigDecimal.ZERO) <= 0
                || customerAmount.compareTo(actualAmount) != 0) {

            transaction.setPaymentStatus("FAILED");
            transaction.setReason(
                    "Submitted payment amount does not match the order total");

        } else {

            // Simulated payment validation
            transaction.setPaymentStatus("SUCCESS");
            transaction.setReason("Payment processed successfully");
        }

     // Release reserved stock when payment fails
        if ("FAILED".equalsIgnoreCase(transaction.getPaymentStatus())) {
            inventoryService.releaseInventory(request.getOrderId());
        }

        paymentRepository.save(transaction);

        return toResult(transaction);
    }

    private PaymentResult toResult(PaymentTransaction transaction) {

        return new PaymentResult(
                transaction.getOrderId(),
                transaction.getAmount(),
                transaction.getPaymentStatus(),
                transaction.getReason());
    }
}
