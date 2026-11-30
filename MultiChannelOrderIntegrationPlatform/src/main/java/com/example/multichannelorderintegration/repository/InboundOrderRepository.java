package com.example.multichannelorderintegration.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.multichannelorderintegration.entity.InboundOrder;

public interface InboundOrderRepository
        extends JpaRepository<InboundOrder, Long> {

    boolean existsByOrderId(String orderId);
    Optional<InboundOrder> findByOrderId(String orderId);
}

