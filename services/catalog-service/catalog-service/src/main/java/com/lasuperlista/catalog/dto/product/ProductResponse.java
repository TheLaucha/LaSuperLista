package com.lasuperlista.catalog.dto.product;

import java.time.Instant;
import java.util.UUID;

public record ProductResponse (UUID id, String name, String normalizedName, UUID categoryId, String categoryName, boolean isActive, Instant createdAt, Instant updatedAt) {}
