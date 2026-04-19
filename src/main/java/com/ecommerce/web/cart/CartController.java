package com.ecommerce.web.cart;

import com.ecommerce.domain.cart.port.in.CartUseCase;
import com.ecommerce.web.cart.dto.AddItemRequest;
import com.ecommerce.web.cart.dto.CartResponse;
import com.ecommerce.web.cart.dto.UpdateItemRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/carts")
public class CartController {

    private final CartUseCase cartUseCase;

    public CartController(CartUseCase cartUseCase) {
        this.cartUseCase = cartUseCase;
    }

    @PostMapping
    public ResponseEntity<CartResponse> createCart() {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CartResponse.from(cartUseCase.createCart()));
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable UUID cartId) {
        return ResponseEntity.ok(CartResponse.from(cartUseCase.getCart(cartId)));
    }

    @PostMapping("/{cartId}/items")
    public ResponseEntity<CartResponse> addItem(
            @PathVariable UUID cartId,
            @Valid @RequestBody AddItemRequest request) {
        return ResponseEntity.ok(CartResponse.from(
                cartUseCase.addItemToCart(cartId, request.productId(), request.quantity())
        ));
    }

    @PatchMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<CartResponse> updateItem(
            @PathVariable UUID cartId,
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateItemRequest request) {
        return ResponseEntity.ok(CartResponse.from(
                cartUseCase.updateItemQuantity(cartId, itemId, request.quantity())
        ));
    }

    @DeleteMapping("/{cartId}/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable UUID cartId,
            @PathVariable UUID itemId) {
        return ResponseEntity.ok(CartResponse.from(
                cartUseCase.removeItemFromCart(cartId, itemId)
        ));
    }

    @DeleteMapping("/{cartId}")
    public ResponseEntity<Void> deleteCart(@PathVariable UUID cartId) {
        cartUseCase.deleteCart(cartId);
        return ResponseEntity.noContent().build();
    }
}
