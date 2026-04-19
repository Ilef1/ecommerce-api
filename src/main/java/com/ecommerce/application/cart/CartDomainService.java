package com.ecommerce.application.cart;

import com.ecommerce.domain.cart.model.Cart;
import com.ecommerce.domain.cart.model.CartItem;
import com.ecommerce.domain.cart.port.in.CartUseCase;
import com.ecommerce.domain.cart.port.out.CartRepositoryPort;
import com.ecommerce.domain.catalog.model.Product;
import com.ecommerce.domain.catalog.port.out.ProductRepositoryPort;
import com.ecommerce.domain.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CartDomainService implements CartUseCase {

    private final CartRepositoryPort cartRepository;
    private final ProductRepositoryPort productRepository;

    public CartDomainService(CartRepositoryPort cartRepository, ProductRepositoryPort productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Cart createCart() {
        return cartRepository.save(Cart.create());
    }

    @Override
    public Cart getCart(UUID cartId) {
        return findCartOrThrow(cartId);
    }

    @Override
    public Cart addItemToCart(UUID cartId, UUID productId, int quantity) {
        Cart cart = findCartOrThrow(cartId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId.toString()));

        if (!product.isAvailable()) {
            throw new IllegalArgumentException("Product '" + product.name() + "' is out of stock");
        }

        CartItem item = CartItem.create(
                product.id(),
                product.name(),
                product.price(),
                quantity
        );

        return cartRepository.save(cart.addItem(item));
    }

    @Override
    public Cart removeItemFromCart(UUID cartId, UUID itemId) {
        Cart cart = findCartOrThrow(cartId);
        return cartRepository.save(cart.removeItem(itemId));
    }

    @Override
    public Cart updateItemQuantity(UUID cartId, UUID itemId, int quantity) {
        Cart cart = findCartOrThrow(cartId);
        return cartRepository.save(cart.updateItemQuantity(itemId, quantity));
    }

    @Override
    public void deleteCart(UUID cartId) {
        if (!cartRepository.existsById(cartId)) {
            throw new ResourceNotFoundException("Cart", cartId.toString());
        }
        cartRepository.deleteById(cartId);
    }

    private Cart findCartOrThrow(UUID cartId) {
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", cartId.toString()));
    }
}
