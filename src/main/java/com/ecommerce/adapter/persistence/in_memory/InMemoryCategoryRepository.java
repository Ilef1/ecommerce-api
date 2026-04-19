package com.ecommerce.adapter.persistence.in_memory;

import com.ecommerce.domain.catalog.model.Category;
import com.ecommerce.domain.catalog.port.out.CategoryRepositoryPort;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


@Repository
public class InMemoryCategoryRepository implements CategoryRepositoryPort {

    private final Map<UUID, Category> store = new ConcurrentHashMap<>();

    @Override
    public Category save(Category category) {
        store.put(category.id(), category);
        return category;
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Category> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public List<Category> findByParentIdIsNull() {
        return store.values().stream()
                .filter(c -> c.parentId() == null)
                .toList();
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

