package com.ecommerce.domain.catalog.port.in;

import com.ecommerce.domain.catalog.model.Category;

import java.util.List;
import java.util.UUID;


public interface CategoryUseCase {

    Category createCategory(String name, String description, UUID parentId);

    Category updateCategory(UUID id, String name, String description);

    void deleteCategory(UUID id);

    Category getCategoryById(UUID id);

    List<Category> getAllCategories();

    List<Category> getRootCategories();

    Category linkProductToCategory(UUID categoryId, UUID productId);

    Category unlinkProductFromCategory(UUID categoryId, UUID productId);

    Category linkCategoryToCategory(UUID parentCategoryId, UUID childCategoryId);

    Category unlinkCategoryFromCategory(UUID parentCategoryId, UUID childCategoryId);
}
