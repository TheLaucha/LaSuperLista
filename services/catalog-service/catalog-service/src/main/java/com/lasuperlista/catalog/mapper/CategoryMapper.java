package com.lasuperlista.catalog.mapper;

import com.lasuperlista.catalog.dto.category.CategoryResponse;
import com.lasuperlista.catalog.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface CategoryMapper {
  @Mapping(target = "isDefault", source = "default")
  CategoryResponse toResponse(Category category);
}
