package com.lasuperlista.catalog.dto.category;

public record UpdateCategoryRequest(
    String name,
    String color,
    String icon
) {
}
