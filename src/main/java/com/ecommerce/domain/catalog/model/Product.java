package com.ecommerce.domain.catalog.model;

import java.math.BigDecimal;
import java.util.UUID;


public record Product(
        UUID id,
        String name,
        BigDecimal price,
        int stockQuantity
) {

    public Product {
        validatePrice(price);
        validateStock(stockQuantity);
    }

    public static Product create(String name, BigDecimal price, int stockQuantity) {
        return new Product(UUID.randomUUID(), name, price, stockQuantity);
    }

    public Product update(String name, BigDecimal price, int stockQuantity) {
        return new Product(id, name, price, stockQuantity);
    }

    public boolean isAvailable() {
        return stockQuantity > 0;
    }

    private static void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be zero or positive");
        }
    }

    private static void validateStock(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
    }
}
