package com.example.multichannelorderintegration.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.multichannelorderintegration.entity.IntegrationError;
import com.example.multichannelorderintegration.service.IntegrationErrorService;

@RestController
@RequestMapping("/api/errors")
public class IntegrationErrorController {

    private final IntegrationErrorService errorService;

    public IntegrationErrorController(
            IntegrationErrorService errorService) {
        this.errorService = errorService;
    }

    @GetMapping
    public List<IntegrationError> getAllErrors() {
        return errorService.getAllErrors();
    }

    @GetMapping("/{id}")
    public ResponseEntity<IntegrationError> getErrorById(
            @PathVariable Long id) {

        return errorService.getErrorById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
