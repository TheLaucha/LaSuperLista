package com.lasuperlista.catalog.dto.category;

import java.util.UUID;
import java.time.Instant;

public record CategoryResponse(
    UUID id,
    String name,
    String normalizedName,
    String color,
    String icon,
    boolean isDefault,
    Instant createdAt,
    Instant updatedAt
) {
  
}

// ¿Por qué `record` y no clases normales? Los `record` de Java son inmutables y están pensados exactamente para esto: objetos que solo cargan datos, sin lógica.
