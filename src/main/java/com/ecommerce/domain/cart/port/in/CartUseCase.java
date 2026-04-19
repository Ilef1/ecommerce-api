package com.ecommerce.domain.cart.port.in;

import com.ecommerce.domain.cart.model.Cart;

import java.util.UUID;


public interface CartUseCase {

    Cart createCart();

    Cart getCart(UUID cartId);

    Cart addItemToCart(UUID cartId, UUID productId, int quantity);

    Cart removeItemFromCart(UUID cartId, UUID itemId);

    Cart updateItemQuantity(UUID cartId, UUID itemId, int quantity);

    void deleteCart(UUID cartId);
}
