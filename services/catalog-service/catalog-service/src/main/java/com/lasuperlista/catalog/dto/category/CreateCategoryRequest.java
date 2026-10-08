package com.lasuperlista.catalog.dto.category;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(
    @NotBlank (message = "El nombre de la categoría no puede estar vacío")
    String name,
    String color,
    String icon
) {
  
}
