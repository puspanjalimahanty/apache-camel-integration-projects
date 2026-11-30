package com.example.multichannelorderintegration.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.multichannelorderintegration.entity.InventoryStock;
import com.example.multichannelorderintegration.repository.InventoryStockRepository;

@Configuration
public class InventoryDataConfig {

    @Bean
    CommandLineRunner loadInventory(InventoryStockRepository repository) {

        return args -> {
            saveStock(repository, "LAPTOP", 10);
            saveStock(repository, "MOBILE", 20);
            saveStock(repository, "KEYBOARD", 50);
            saveStock(repository, "MOUSE", 100);
        };
    }

    private void saveStock(
            InventoryStockRepository repository,
            String productCode,
            int quantity) {

    	if (repository.findByProductCode(productCode).isEmpty()) {
            InventoryStock stock = new InventoryStock();
            stock.setProductCode(productCode);
            stock.setAvailableQuantity(quantity);
            repository.save(stock);
        }
    }
}
