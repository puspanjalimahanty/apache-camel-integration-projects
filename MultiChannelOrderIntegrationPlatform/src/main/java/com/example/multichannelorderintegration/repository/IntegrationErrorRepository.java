package com.example.multichannelorderintegration.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.multichannelorderintegration.entity.IntegrationError;


public interface IntegrationErrorRepository
        extends JpaRepository<IntegrationError, Long> {
}
