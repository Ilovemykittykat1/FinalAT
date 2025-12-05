package com.example.product_api.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.product_api.model.Product;
import com.example.product_api.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // Added for assignment service layer requirement
    // This method returns all products from the database
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Added for assignment service layer requirement
    // Gets a product by ID using the repository
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Added for service pattern
    // Saves a product to the database
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    // Updates an existing product
    public Optional<Product> updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setPrice(updatedProduct.getPrice());
            product.setCategory(updatedProduct.getCategory());
            product.setQuantity(updatedProduct.getQuantity());
            product.setRestockLevel(updatedProduct.getRestockLevel());
            return productRepository.save(product);
        });
    }

    // Deletes a product by ID
    public boolean deleteProduct(Long id) {
        return productRepository.findById(id).map(product -> {
            productRepository.delete(product);
            return true;
        }).orElse(false);
    }

    // Added for low stock feature
    // Returns only products that need restocking
    public List<Product> getLowStockProducts() {
        return productRepository.findAll()
                .stream()
                .filter(Product::needsRestock)
                .toList();
    }
}
