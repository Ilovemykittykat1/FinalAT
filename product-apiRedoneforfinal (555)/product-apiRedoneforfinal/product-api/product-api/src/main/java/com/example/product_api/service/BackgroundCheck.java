package com.example.product_api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BackgroundCheck {

    @Autowired
    private ProductService productService;

    @Autowired
    private RestockService restockService;

    public BackgroundCheck() {
        Thread thread = new Thread(() -> {
            while (true) {
                try {
                    var lowStock = productService.getLowStockProducts();

                    for (var product : lowStock) {

                        if (product.getName() != null && !product.getName().isEmpty()) {
                            restockService.logLowStock(product);
                        }

                    }

                    Thread.sleep(5000);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        thread.setDaemon(true);
        thread.start();
    }
}
