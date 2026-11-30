package com.example.multichannelorderintegration.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.example.multichannelorderintegration.dto.CanonicalOrder;
import com.example.multichannelorderintegration.entity.Product;
import com.example.multichannelorderintegration.repository.ProductRepository;

@Service
public class ProductPricingService {

    private final ProductRepository productRepository;

    public ProductPricingService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void calculateOrderAmount(CanonicalOrder order) {

        Product product = productRepository
                .findByProductCode(order.getProductCode())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found: " + order.getProductCode()));

        BigDecimal unitPrice = product.getUnitPrice();

        BigDecimal totalAmount = unitPrice.multiply(
                BigDecimal.valueOf(order.getQuantity()));

        order.setUnitPrice(unitPrice);
        order.setTotalAmount(totalAmount);
    }
}

