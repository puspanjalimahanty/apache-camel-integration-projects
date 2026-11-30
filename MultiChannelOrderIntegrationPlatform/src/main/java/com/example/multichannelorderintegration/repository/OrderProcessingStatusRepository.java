package com.example.multichannelorderintegration.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.multichannelorderintegration.entity.OrderProcessingStatus;

public interface OrderProcessingStatusRepository
        extends JpaRepository<OrderProcessingStatus, Long> {

    Optional<OrderProcessingStatus> findByOrderId(String orderId);
}
