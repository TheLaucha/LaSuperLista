package com.lasuperlista.catalog.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.lasuperlista.catalog.dto.product.ProductResponse;
import com.lasuperlista.catalog.entity.Product;

@Mapper (componentModel = "spring")
public interface ProductMapper {
  @Mapping(target = "categoryId", source = "category.id")
  @Mapping(target = "categoryName", source = "category.name")
  @Mapping (target = "isActive", source = "active")
  ProductResponse toResponse(Product product);
}

// Mapper de MapStruct: convierte la entidad de BD (Product) al DTO de salida (ProductResponse).
// 'componentModel = "spring"' permite inyectarlo como un bean más en servicios/controladores.
// Los campos con el mismo nombre se copian solos; @Mapping se usa cuando cambian de nombre
// o vienen de un objeto anidado (como sacar id y name desde 'category').