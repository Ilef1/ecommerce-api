package com.ecommerce.domain.cart.port.out;


import com.ecommerce.domain.cart.model.Cart;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface CartRepositoryPort {

    Cart save(Cart cart);

    Optional<Cart> findById(UUID id);

    List<Cart> findAll();

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
