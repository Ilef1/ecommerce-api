package com.ecommerce.web.catalog;

import com.ecommerce.domain.catalog.port.in.ProductUseCase;

import com.ecommerce.web.catalog.dto.ProductRequest;
import com.ecommerce.web.catalog.dto.ProductResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductUseCase productUseCase;

    public ProductController(ProductUseCase productUseCase) {
        this.productUseCase = productUseCase;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProductResponse.from(
                        productUseCase.createProduct(request.name(), request.price(), request.stockQuantity())
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ProductResponse.from(
                productUseCase.updateProduct(id, request.name(), request.price(), request.stockQuantity())
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id) {
        productUseCase.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable UUID id) {
        return ResponseEntity.ok(ProductResponse.from(productUseCase.getProductById(id)));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {
        return ResponseEntity.ok(
                productUseCase.getAllProducts().stream()
                        .map(ProductResponse::from)
                        .toList()
        );
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<ProductResponse>> getProductsByCategory(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(
                productUseCase.getProductsByCategoryId(categoryId).stream()
                        .map(ProductResponse::from)
                        .toList()
        );
    }
}
