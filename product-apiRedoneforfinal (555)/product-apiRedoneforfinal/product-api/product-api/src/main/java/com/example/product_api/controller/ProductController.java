package com.example.product_api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.product_api.model.AlertEvent;
import com.example.product_api.model.Product;
import com.example.product_api.model.RestockLog;
import com.example.product_api.service.ProductService;
import com.example.product_api.service.RestockService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")   // allow HTML page to call backend
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private RestockService restockService;

    // Get ALL products
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Get product by ID
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Create product
    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.saveProduct(product);
    }

    // Update product
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product productDetails) {

        return productService.updateProduct(id, productDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete product
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        boolean deleted = productService.deleteProduct(id);
        return deleted ? ResponseEntity.ok().build()
                       : ResponseEntity.notFound().build();
    }

    // Low stock
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productService.getLowStockProducts();
    }

    // Restock
    @PostMapping("/restock/{id}")
    public ResponseEntity<String> restockProduct(
            @PathVariable Long id,
            @RequestParam int amount) {

        boolean success = restockService.restockProduct(id, amount);

        return success
                ? ResponseEntity.ok("Product restocked by " + amount)
                : ResponseEntity.notFound().build();
    }

    // Logs
    @GetMapping("/logs")
    public List<RestockLog> getRestockLogs() {
        return restockService.getAllLogs();
    }

    // Alerts
    @GetMapping("/alerts")
    public List<AlertEvent> getAlerts() {
        return restockService.getAllAlerts();
    }
}
