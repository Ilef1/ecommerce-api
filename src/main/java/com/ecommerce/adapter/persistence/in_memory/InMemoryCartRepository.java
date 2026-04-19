package com.ecommerce.adapter.persistence.in_memory;

import com.ecommerce.domain.cart.model.Cart;
import com.ecommerce.domain.cart.port.out.CartRepositoryPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCartRepository implements CartRepositoryPort {

    private final Map<UUID, Cart> store = new ConcurrentHashMap<>();

    @Override
    public Cart save(Cart cart) {
        store.put(cart.id(), cart);
        return cart;
    }

    @Override
    public Optional<Cart> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Cart> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void deleteById(UUID id) {
        store.remove(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return store.containsKey(id);
    }
}

