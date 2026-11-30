package com.example.multichannelorderintegration.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.multichannelorderintegration.entity.Product;
import com.example.multichannelorderintegration.repository.ProductRepository;

@Configuration
public class ProductDataConfig {

    @Bean
    CommandLineRunner loadProducts(ProductRepository repository) {
        return args -> {

            saveProduct(repository, "LAPTOP", "Laptop", "55000.00");
            saveProduct(repository, "MOBILE", "Mobile Phone", "25000.00");
            saveProduct(repository, "KEYBOARD", "Keyboard", "1500.00");
            saveProduct(repository, "MOUSE", "Mouse", "800.00");
        };
    }

    private void saveProduct(ProductRepository repository,
                             String code,
                             String name,
                             String price) {

        if (repository.findByProductCode(code).isEmpty()) {
            Product product = new Product();
            product.setProductCode(code);
            product.setProductName(name);
            product.setUnitPrice(new BigDecimal(price));

            repository.save(product);
        }
    }
}
