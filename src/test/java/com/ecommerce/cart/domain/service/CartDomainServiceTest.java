package com.ecommerce.cart.domain.service;

import com.ecommerce.application.cart.CartDomainService;
import com.ecommerce.domain.cart.model.Cart;
import com.ecommerce.domain.cart.model.CartItem;
import com.ecommerce.domain.cart.port.out.CartRepositoryPort;
import com.ecommerce.domain.catalog.model.Product;
import com.ecommerce.domain.catalog.port.out.ProductRepositoryPort;
import com.ecommerce.domain.common.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartDomainService")
class CartDomainServiceTest {

    @Mock
    private CartRepositoryPort cartRepository;

    @Mock
    private ProductRepositoryPort productRepository;

    @InjectMocks
    private CartDomainService cartService;

    @Nested
    @DisplayName("createCart")
    class CreateCart {

        @Test
        @DisplayName("should create an empty cart")
        void shouldCreateEmptyCart() {
            Cart cart = Cart.create();
            when(cartRepository.save(any())).thenReturn(cart);

            Cart result = cartService.createCart();

            assertThat(result).isNotNull();
            assertThat(result.items()).isEmpty();
            assertThat(result.getTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        }
    }

    @Nested
    @DisplayName("addItemToCart")
    class AddItem {

        @Test
        @DisplayName("should add a product to the cart")
        void shouldAddItem() {
            Cart cart = Cart.create();
            UUID cartId = cart.id();
            Product product = Product.create("Phone", BigDecimal.valueOf(299.99), 5);

            when(cartRepository.findById(cartId)).thenReturn(Optional.of(cart));
            when(productRepository.findById(product.id())).thenReturn(Optional.of(product));
            when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            Cart result = cartService.addItemToCart(cartId, product.id(), 2);

            assertThat(result.items()).hasSize(1);
            assertThat(result.getTotal()).isEqualByComparingTo(BigDecimal.valueOf(599.98));
        }

        @Test
        @DisplayName("should throw when product is out of stock")
        void shouldThrowWhenOutOfStock() {
            Cart cart = Cart.create();
            Product outOfStock = Product.create("Phone", BigDecimal.valueOf(299.99), 0);

            when(cartRepository.findById(cart.id())).thenReturn(Optional.of(cart));
            when(productRepository.findById(outOfStock.id())).thenReturn(Optional.of(outOfStock));

            assertThatThrownBy(() -> cartService.addItemToCart(cart.id(), outOfStock.id(), 1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("out of stock");
        }

        @Test
        @DisplayName("should throw when cart does not exist")
        void shouldThrowWhenCartNotFound() {
            UUID missingId = UUID.randomUUID();
            when(cartRepository.findById(missingId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartService.addItemToCart(missingId, UUID.randomUUID(), 1))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("removeItemFromCart")
    class RemoveItem {

        @Test
        @DisplayName("should remove item from cart")
        void shouldRemoveItem() {
            Product product = Product.create("Laptop", BigDecimal.valueOf(999), 3);
            Cart cart = Cart.create();
            Cart cartWithItem = cart.addItem(
                   CartItem.create(
                            product.id(), product.name(), product.price(), 1));
            UUID itemId = cartWithItem.items().get(0).id();

            when(cartRepository.findById(cartWithItem.id())).thenReturn(Optional.of(cartWithItem));
            when(cartRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            Cart result = cartService.removeItemFromCart(cartWithItem.id(), itemId);

            assertThat(result.items()).isEmpty();
        }
    }

    @Nested
    @DisplayName("getTotal")
    class GetTotal {

        @Test
        @DisplayName("should compute correct total for multiple items")
        void shouldComputeTotal() {
            Cart cart = Cart.create()
                    .addItem(CartItem.create(
                            UUID.randomUUID(), "Phone", BigDecimal.valueOf(300), 2))
                    .addItem(CartItem.create(
                            UUID.randomUUID(), "Case", BigDecimal.valueOf(20), 3));

            assertThat(cart.getTotal()).isEqualByComparingTo(BigDecimal.valueOf(660));
        }
    }
}
