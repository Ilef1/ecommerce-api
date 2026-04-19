package com.ecommerce.domain.catalog.port.out;


import com.ecommerce.domain.catalog.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ProductRepositoryPort {

    Product save(Product product);

    Optional<Product> findById(UUID id);

    List<Product> findAll();

    List<Product> findAllByIds(List<UUID> ids);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
