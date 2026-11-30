package com.example.multichannelorderintegration.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.multichannelorderintegration.entity.NotificationRecord;

public interface NotificationRecordRepository
        extends JpaRepository<NotificationRecord, Long> {

    Optional<NotificationRecord> findByOrderId(String orderId);
}
