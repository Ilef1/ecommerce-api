package com.ecommerce.web.catalog;

import com.ecommerce.domain.catalog.port.in.CategoryUseCase;
import com.ecommerce.web.catalog.dto.CategoryRequest;

import com.ecommerce.web.catalog.dto.CategoryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryUseCase categoryUseCase;

    public CategoryController(CategoryUseCase categoryUseCase) {
        this.categoryUseCase = categoryUseCase;
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CategoryResponse.from(
                        categoryUseCase.createCategory(request.name(), request.description(), request.parentId())
                ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(CategoryResponse.from(
                categoryUseCase.updateCategory(id, request.name(), request.description())
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryUseCase.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategory(@PathVariable UUID id) {
        return ResponseEntity.ok(CategoryResponse.from(categoryUseCase.getCategoryById(id)));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(
                categoryUseCase.getAllCategories().stream()
                        .map(CategoryResponse::from)
                        .toList()
        );
    }

    @GetMapping("/roots")
    public ResponseEntity<List<CategoryResponse>> getRootCategories() {
        return ResponseEntity.ok(
                categoryUseCase.getRootCategories().stream()
                        .map(CategoryResponse::from)
                        .toList()
        );
    }

    @PostMapping("/{categoryId}/products/{productId}")
    public ResponseEntity<CategoryResponse> linkProduct(
            @PathVariable UUID categoryId,
            @PathVariable UUID productId) {
        return ResponseEntity.ok(CategoryResponse.from(
                categoryUseCase.linkProductToCategory(categoryId, productId)
        ));
    }

    @DeleteMapping("/{categoryId}/products/{productId}")
    public ResponseEntity<CategoryResponse> unlinkProduct(
            @PathVariable UUID categoryId,
            @PathVariable UUID productId) {
        return ResponseEntity.ok(CategoryResponse.from(
                categoryUseCase.unlinkProductFromCategory(categoryId, productId)
        ));
    }

    @PostMapping("/{parentCategoryId}/categories/{childCategoryId}")
    public ResponseEntity<CategoryResponse> linkCategory(
            @PathVariable UUID parentCategoryId,
            @PathVariable UUID childCategoryId) {
        return ResponseEntity.ok(CategoryResponse.from(
                categoryUseCase.linkCategoryToCategory(parentCategoryId, childCategoryId)
        ));
    }

    @DeleteMapping("/{parentCategoryId}/categories/{childCategoryId}")
    public ResponseEntity<CategoryResponse> unlinkCategory(
            @PathVariable UUID parentCategoryId,
            @PathVariable UUID childCategoryId) {
        return ResponseEntity.ok(CategoryResponse.from(
                categoryUseCase.unlinkCategoryFromCategory(parentCategoryId, childCategoryId)
        ));
    }
}
