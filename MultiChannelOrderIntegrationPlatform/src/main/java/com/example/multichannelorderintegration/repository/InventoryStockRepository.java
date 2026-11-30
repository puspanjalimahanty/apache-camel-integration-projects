package com.example.multichannelorderintegration.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.example.multichannelorderintegration.entity.InventoryStock;

import jakarta.persistence.LockModeType;

public interface InventoryStockRepository
        extends JpaRepository<InventoryStock, Long> {

    // Used during application startup
    Optional<InventoryStock> findByProductCode(String productCode);

    // Used during inventory reservation
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InventoryStock> findWithLockByProductCode(String productCode);
}
