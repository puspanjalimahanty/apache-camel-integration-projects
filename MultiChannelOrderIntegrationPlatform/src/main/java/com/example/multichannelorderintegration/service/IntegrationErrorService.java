package com.example.multichannelorderintegration.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.multichannelorderintegration.entity.IntegrationError;
import com.example.multichannelorderintegration.repository.IntegrationErrorRepository;

@Service
public class IntegrationErrorService {

    private final IntegrationErrorRepository errorRepository;

    public IntegrationErrorService(
            IntegrationErrorRepository errorRepository) {
        this.errorRepository = errorRepository;
    }
    
    
    public List<IntegrationError> getAllErrors() {
        return errorRepository.findAll(
                Sort.by(Sort.Direction.DESC, "occurredAt"));
    }

    public Optional<IntegrationError> getErrorById(Long id) {
        return errorRepository.findById(id);
    }

    public void recordFailure(
            String serviceName,
            String routeId,
            Exception exception,
            String failedMessage) {

        IntegrationError error = new IntegrationError();

        error.setServiceName(serviceName);
        error.setRouteId(routeId);
        error.setExceptionType(
                exception.getClass().getSimpleName());
        error.setErrorMessage(exception.getMessage());
        error.setFailedMessage(failedMessage);

        errorRepository.save(error);
    }
}

