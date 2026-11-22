package com.lasuperlista.catalog.dto.product;

public record CreateProductResult (
  ProductResponse product,
  boolean created
) {
  
}
