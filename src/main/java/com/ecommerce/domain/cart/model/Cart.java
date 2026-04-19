package com.ecommerce.domain.cart.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


public record Cart(
        UUID id,
        Instant createdAt,
        List<CartItem> items
) {
    public Cart {
        items = items != null ? List.copyOf(items) : List.of();
    }

    public static Cart create() {
        return new Cart(UUID.randomUUID(), Instant.now(), List.of());
    }

    public Cart addItem(CartItem newItem) {
        Optional<CartItem> existing = findItemByProductId(newItem.productId());
        if (existing.isPresent()) {
            return updateItemQuantity(existing.get().id(),
                    existing.get().quantity() + newItem.quantity());
        }
        List<CartItem> updated = new ArrayList<>(items);
        updated.add(newItem);
        return new Cart(id, createdAt, updated);
    }

    public Cart removeItem(UUID itemId) {
        boolean exists = items.stream().anyMatch(i -> i.id().equals(itemId));
        if (!exists) {
            throw new IllegalArgumentException("Item not found in cart: " + itemId);
        }
        return new Cart(id, createdAt,
                items.stream().filter(i -> !i.id().equals(itemId)).toList());
    }

    public Cart updateItemQuantity(UUID itemId, int newQuantity) {
        boolean exists = items.stream().anyMatch(i -> i.id().equals(itemId));
        if (!exists) {
            throw new IllegalArgumentException("Item not found in cart: " + itemId);
        }
        return new Cart(id, createdAt,
                items.stream()
                        .map(i -> i.id().equals(itemId) ? i.updateQuantity(newQuantity) : i)
                        .toList());
    }

    public BigDecimal getTotal() {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(CartItem::quantity).sum();
    }

    private Optional<CartItem> findItemByProductId(UUID productId) {
        return items.stream()
                .filter(i -> i.productId().equals(productId))
                .findFirst();
    }
}
