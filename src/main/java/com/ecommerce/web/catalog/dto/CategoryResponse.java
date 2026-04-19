package com.ecommerce.web.catalog.dto;

import com.ecommerce.domain.catalog.model.Category;

import java.util.List;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String description,
        UUID parentId,
        List<UUID> subCategoryIds,
        List<UUID> productIds
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.id(),
                category.name(),
                category.description(),
                category.parentId(),
                category.subCategoryIds(),
                category.productIds()
        );
    }
}
