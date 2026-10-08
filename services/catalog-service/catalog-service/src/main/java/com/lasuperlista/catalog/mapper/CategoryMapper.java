package com.lasuperlista.catalog.mapper;

import com.lasuperlista.catalog.dto.category.CategoryResponse;
import com.lasuperlista.catalog.entity.Category;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CategoryMapper {
  CategoryResponse toResponse(Category category);
}
