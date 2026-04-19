package com.ecommerce.web.catalog.dto;

import com.ecommerce.domain.catalog.model.Product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        BigDecimal price,
        int stockQuantity,
        boolean available
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.id(),
                product.name(),
                product.price(),
                product.stockQuantity(),
                product.isAvailable()
        );
    }
}
