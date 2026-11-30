package com.example.multichannelorderintegration.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.multichannelorderintegration.dto.CanonicalOrder;
import com.example.multichannelorderintegration.entity.InboundOrder;
import com.example.multichannelorderintegration.repository.InboundOrderRepository;

@Service
public class OrderPersistenceService {

    private final InboundOrderRepository repository;

    public OrderPersistenceService(InboundOrderRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveOrder(CanonicalOrder order) {

        if (repository.existsByOrderId(order.getOrderId())) {
            throw new IllegalArgumentException(
                "Duplicate order ID: " + order.getOrderId()
            );
        }

        InboundOrder entity = new InboundOrder();

        entity.setOrderId(order.getOrderId());
        entity.setCustomerName(order.getCustomerName());
        entity.setCustomerEmail(order.getCustomerEmail());
        entity.setProductCode(order.getProductCode());
        entity.setQuantity(order.getQuantity());
        entity.setSourceChannel(order.getSourceChannel());
        entity.setReceivedAt(order.getReceivedAt());
        entity.setStatus("RECEIVED");
        entity.setUnitPrice(order.getUnitPrice());
        entity.setTotalAmount(order.getTotalAmount());

        repository.save(entity);
    }
}

