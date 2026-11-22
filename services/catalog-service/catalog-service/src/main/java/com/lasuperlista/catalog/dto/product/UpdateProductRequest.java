package com.lasuperlista.catalog.dto.product;

import java.util.UUID;

public record UpdateProductRequest (
  String name,
  UUID categoryId,
  boolean isActive
){}