package com.ecommerce.domain.catalog.port.in;

import com.ecommerce.domain.catalog.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface ProductUseCase {

    Product createProduct(String name, BigDecimal price, int stockQuantity);

    Product updateProduct(UUID id, String name, BigDecimal price, int stockQuantity);

    void deleteProduct(UUID id);

    Product getProductById(UUID id);

    List<Product> getAllProducts();

    List<Product> getProductsByCategoryId(UUID categoryId);
}
