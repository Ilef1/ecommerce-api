package com.ecommerce.web.cart.dto;

import com.ecommerce.domain.cart.model.Cart;
import com.ecommerce.domain.cart.model.CartItem;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        UUID id,
        Instant createdAt,
        List<CartItemResponse> items,
        BigDecimal total,
        int totalItemCount
) {
    public static CartResponse from(Cart cart) {
        return new CartResponse(
                cart.id(),
                cart.createdAt(),
                cart.items().stream().map(CartItemResponse::from).toList(),
                cart.getTotal(),
                cart.getTotalItemCount()
        );
    }

    public record CartItemResponse(
            UUID id,
            UUID productId,
            String productName,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal subtotal
    ) {
        public static CartItemResponse from(CartItem item) {
            return new CartItemResponse(
                    item.id(),
                    item.productId(),
                    item.productName(),
                    item.unitPrice(),
                    item.quantity(),
                    item.getSubtotal()
            );
        }
    }
}
