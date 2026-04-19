package com.ecommerce.catalog.domain.service;


import com.ecommerce.application.catalog.CategoryDomainService;

import com.ecommerce.domain.catalog.model.Category;
import com.ecommerce.domain.catalog.model.Product;
import com.ecommerce.domain.catalog.port.out.CategoryRepositoryPort;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryDomainService")
class CategoryDomainServiceTest {

    @Mock
    private CategoryRepositoryPort categoryRepository;

    @Mock
    private ProductRepositoryPort productRepository;

    @InjectMocks
    private CategoryDomainService categoryService;

    @Nested
    @DisplayName("createCategory")
    class CreateCategory {

        @Test
        @DisplayName("should create a root category when no parentId is provided")
        void shouldCreateRootCategory() {
            Category saved = Category.create("Electronics", "All electronics", null);
            when(categoryRepository.save(any())).thenReturn(saved);

            Category result = categoryService.createCategory("Electronics", "All electronics", null);

            assertThat(result.name()).isEqualTo("Electronics");
            assertThat(result.parentId()).isNull();
            verify(categoryRepository, times(1)).save(any());
        }

        @Test
        @DisplayName("should create a sub-category when valid parentId is provided")
        void shouldCreateSubCategory() {
            UUID parentId = UUID.randomUUID();
            Category parent = Category.create("Electronics", "All electronics", null);
            Category child = Category.create("Phones", "Mobile phones", parentId);

            when(categoryRepository.existsById(parentId)).thenReturn(true);
            when(categoryRepository.save(any())).thenReturn(child);
            when(categoryRepository.findById(parentId)).thenReturn(Optional.of(parent));

            Category result = categoryService.createCategory("Phones", "Mobile phones", parentId);

            assertThat(result.name()).isEqualTo("Phones");
            verify(categoryRepository, times(2)).save(any());
        }

        @Test
        @DisplayName("should throw ResourceNotFoundException when parentId does not exist")
        void shouldThrowWhenParentNotFound() {
            UUID missingId = UUID.randomUUID();
            when(categoryRepository.existsById(missingId)).thenReturn(false);

            assertThatThrownBy(() -> categoryService.createCategory("Phones", "desc", missingId))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("linkProductToCategory")
    class LinkProduct {

        @Test
        @DisplayName("should link a product to a category")
        void shouldLinkProduct() {
            UUID categoryId = UUID.randomUUID();
            UUID productId = UUID.randomUUID();
            Category category = Category.create("Electronics", "desc", null);
            Product product = Product.create("Phone", BigDecimal.valueOf(499), 10);

            when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
            when(productRepository.existsById(productId)).thenReturn(true);
            when(categoryRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            Category result = categoryService.linkProductToCategory(categoryId, productId);

            assertThat(result.productIds()).contains(productId);
        }
    }

    @Nested
    @DisplayName("getAllCategories")
    class GetAll {

        @Test
        @DisplayName("should return all categories")
        void shouldReturnAll() {
            List<Category> categories = List.of(
                    Category.create("A", "desc A", null),
                    Category.create("B", "desc B", null)
            );
            when(categoryRepository.findAll()).thenReturn(categories);

            List<Category> result = categoryService.getAllCategories();

            assertThat(result).hasSize(2);
        }
    }
}
