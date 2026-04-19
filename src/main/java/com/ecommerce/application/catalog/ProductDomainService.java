package com.ecommerce.application.catalog;

import com.ecommerce.domain.catalog.model.Product;
import com.ecommerce.domain.catalog.port.in.ProductUseCase;
import com.ecommerce.domain.catalog.port.out.CategoryRepositoryPort;
import com.ecommerce.domain.catalog.port.out.ProductRepositoryPort;
import com.ecommerce.domain.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class ProductDomainService implements ProductUseCase {

    private final ProductRepositoryPort productRepository;
    private final CategoryRepositoryPort categoryRepository;

    public ProductDomainService(ProductRepositoryPort productRepository, CategoryRepositoryPort categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Product createProduct(String name, BigDecimal price, int stockQuantity) {
        Product product = Product.create(name, price, stockQuantity);
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(UUID id, String name, BigDecimal price, int stockQuantity) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id.toString()));
        return productRepository.save(existing.update(name, price, stockQuantity));
    }

    @Override
    public void deleteProduct(UUID id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", id.toString());
        }
        productRepository.deleteById(id);
    }

    @Override
    public Product getProductById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id.toString()));
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategoryId(UUID categoryId) {
        return categoryRepository.findById(categoryId)
                .map(category -> productRepository.findAllByIds(category.productIds()))
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId.toString()));
    }
}
