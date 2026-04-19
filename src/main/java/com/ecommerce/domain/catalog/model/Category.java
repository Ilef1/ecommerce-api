package com.ecommerce.domain.catalog.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public record Category(
        UUID id,
        String name,
        String description,
        UUID parentId,
        List<UUID> subCategoryIds,
        List<UUID> productIds
) {
    public Category {
        subCategoryIds = subCategoryIds != null ? List.copyOf(subCategoryIds) : List.of();
        productIds     = productIds     != null ? List.copyOf(productIds)     : List.of();
    }

    public static Category create(String name, String description, UUID parentId) {
        return new Category(UUID.randomUUID(), name, description, parentId, List.of(), List.of());
    }

    public Category rename(String newName, String newDescription) {
        return new Category(id, newName, newDescription, parentId, subCategoryIds, productIds);
    }

    public Category addSubCategory(UUID subCategoryId) {
        if (subCategoryIds.contains(subCategoryId)) {
            throw new IllegalArgumentException("Sub-category already linked");
        }
        List<UUID> updated = new ArrayList<>(subCategoryIds);
        updated.add(subCategoryId);
        return new Category(id, name, description, parentId, updated, productIds);
    }

    public Category removeSubCategory(UUID subCategoryId) {
        List<UUID> updated = new ArrayList<>(subCategoryIds);
        updated.remove(subCategoryId);
        return new Category(id, name, description, parentId, updated, productIds);
    }

    public Category addProduct(UUID productId) {
        if (productIds.contains(productId)) {
            throw new IllegalArgumentException("Product already linked to this category");
        }
        List<UUID> updated = new ArrayList<>(productIds);
        updated.add(productId);
        return new Category(id, name, description, parentId, subCategoryIds, updated);
    }

    public Category removeProduct(UUID productId) {
        List<UUID> updated = new ArrayList<>(productIds);
        updated.remove(productId);
        return new Category(id, name, description, parentId, subCategoryIds, updated);
    }
}
