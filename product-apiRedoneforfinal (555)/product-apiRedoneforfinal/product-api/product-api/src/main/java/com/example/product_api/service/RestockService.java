package com.example.product_api.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.product_api.model.AlertEvent;
import com.example.product_api.model.Product;
import com.example.product_api.model.RestockLog;
import com.example.product_api.repository.ProductRepository;
import com.example.product_api.repository.AlertEventRepository;
import com.example.product_api.repository.RestockLogRepository;

@Service
public class RestockService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RestockLogRepository restockLogRepository;

    @Autowired
    private AlertEventRepository alertEventRepository;

    // Restock a product
    public boolean restockProduct(Long id, int amount) {

        return productRepository.findById(id).map(product -> {

            product.setQuantity(product.getQuantity() + amount);
            productRepository.save(product);

            // Save restock log
            RestockLog log = new RestockLog();
            log.setProductId(id);
            log.setMessage("Product restocked by " + amount + " units.");
            log.setTime(now());
            restockLogRepository.save(log);

            return true;

        }).orElse(false);
    }

    // Log low stock — NOW PREVENTS DUPLICATE SPAM
    public void logLowStock(Product product) {

        // Check if we already logged this exact alert
        List<AlertEvent> recentAlerts = alertEventRepository.findAll();

        boolean alreadyLogged = recentAlerts.stream().anyMatch(alert ->
                alert.getAlertMessage() != null &&
                alert.getAlertMessage().contains("Low stock alert for product: " + product.getName())
        );

        // If alert already exists, do NOT spam the list
        if (alreadyLogged) {
            return;
        }

        // Save alert (first and only time)
        AlertEvent alert = new AlertEvent();
        alert.setAlertMessage("Low stock alert for product: " + product.getName());
        alert.setTime(now());
        alertEventRepository.save(alert);

        // Save restock log
        RestockLog log = new RestockLog();
        log.setProductId(product.getId());
        log.setMessage("Low stock event triggered.");
        log.setTime(now());
        restockLogRepository.save(log);
    }

    // Time helper
    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Get logs
    public List<RestockLog> getAllLogs() {
        return restockLogRepository.findAll();
    }

    // Get alerts
    public List<AlertEvent> getAllAlerts() {
        return alertEventRepository.findAll();
    }
}
