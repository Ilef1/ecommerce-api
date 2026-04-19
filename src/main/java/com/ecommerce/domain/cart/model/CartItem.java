package com.ecommerce.domain.cart.model;

import java.math.BigDecimal;
import java.util.UUID;


public record CartItem(
        UUID id,
        UUID productId,
        String productName,
        BigDecimal unitPrice,
        int quantity
) {

    public CartItem {
        validateQuantity(quantity);
    }

    public static CartItem create(UUID productId, String productName, BigDecimal unitPrice, int quantity) {
        return new CartItem(UUID.randomUUID(), productId, productName, unitPrice, quantity);
    }

    public CartItem updateQuantity(int newQuantity) {
        return new CartItem(id, productId, productName, unitPrice, newQuantity);
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private static void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }
}
