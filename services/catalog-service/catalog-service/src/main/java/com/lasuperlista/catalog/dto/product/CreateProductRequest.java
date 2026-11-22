package com.lasuperlista.catalog.dto.product;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateProductRequest (
  @NotBlank (message = "El nombre del producto no puede estar vacío")
  String name, 

  @NotNull (message = "La categoría es obligatoria")
  UUID categoryId) {
}
