package com.ecommerce.application.catalog;

import com.ecommerce.domain.catalog.model.Category;
import com.ecommerce.domain.catalog.port.in.CategoryUseCase;
import com.ecommerce.domain.catalog.port.out.CategoryRepositoryPort;
import com.ecommerce.domain.catalog.port.out.ProductRepositoryPort;
import com.ecommerce.domain.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CategoryDomainService implements CategoryUseCase {

    private final CategoryRepositoryPort categoryRepository;
    private final ProductRepositoryPort productRepository;

    public CategoryDomainService(CategoryRepositoryPort categoryRepository, ProductRepositoryPort productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Category createCategory(String name, String description, UUID parentId) {
        if (parentId != null && !categoryRepository.existsById(parentId)) {
            throw new ResourceNotFoundException("Category", parentId.toString());
        }
        Category category = Category.create(name, description, parentId);
        Category saved = categoryRepository.save(category);

        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", parentId.toString()));
            categoryRepository.save(parent.addSubCategory(saved.id()));
        }
        return saved;
    }

    @Override
    public Category updateCategory(UUID id, String name, String description) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id.toString()));
        return categoryRepository.save(existing.rename(name, description));
    }

    @Override
    public void deleteCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id.toString()));
        if (category.parentId() != null) {
            categoryRepository.findById(category.parentId()).ifPresent(parent ->
                    categoryRepository.save(parent.removeSubCategory(id)));
        }
        categoryRepository.deleteById(id);
    }

    @Override
    public Category getCategoryById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id.toString()));
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Category> getRootCategories() {
        return categoryRepository.findByParentIdIsNull();
    }

    @Override
    public Category linkProductToCategory(UUID categoryId, UUID productId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId.toString()));
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", productId.toString());
        }
        return categoryRepository.save(category.addProduct(productId));
    }

    @Override
    public Category unlinkProductFromCategory(UUID categoryId, UUID productId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", categoryId.toString()));
        return categoryRepository.save(category.removeProduct(productId));
    }

    @Override
    public Category linkCategoryToCategory(UUID parentCategoryId, UUID childCategoryId) {
        if (parentCategoryId.equals(childCategoryId)) {
            throw new IllegalArgumentException("A category cannot be linked to itself");
        }
        Category parentCategory = categoryRepository.findById(parentCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", parentCategoryId.toString()));
        Category childCategory = categoryRepository.findById(childCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", childCategoryId.toString()));

        Category updatedParent = categoryRepository.save(parentCategory.addSubCategory(childCategoryId));

        Category updatedChild = new Category(
                childCategory.id(),
                childCategory.name(),
                childCategory.description(),
                parentCategoryId,
                childCategory.subCategoryIds(),
                childCategory.productIds()
        );
        categoryRepository.save(updatedChild);

        return updatedParent;
    }

    @Override
    public Category unlinkCategoryFromCategory(UUID parentCategoryId, UUID childCategoryId) {
        Category parentCategory = categoryRepository.findById(parentCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", parentCategoryId.toString()));
        Category childCategory = categoryRepository.findById(childCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", childCategoryId.toString()));

        Category updatedParent = categoryRepository.save(parentCategory.removeSubCategory(childCategoryId));

        Category updatedChild = new Category(
                childCategory.id(),
                childCategory.name(),
                childCategory.description(),
                null,
                childCategory.subCategoryIds(),
                childCategory.productIds()
        );
        categoryRepository.save(updatedChild);

        return updatedParent;
    }
}
