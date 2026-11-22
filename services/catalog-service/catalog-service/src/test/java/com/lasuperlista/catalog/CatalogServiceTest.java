package com.lasuperlista.catalog;

import com.lasuperlista.catalog.dto.category.CreateCategoryRequest;
import com.lasuperlista.catalog.exception.DuplicateResourceException;
import com.lasuperlista.catalog.mapper.CategoryMapper;
import com.lasuperlista.catalog.repository.CategoryRepository;
import com.lasuperlista.catalog.service.CategoryService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void shouldRejectDuplicateCategoryName() {
        when(categoryRepository.existsByNormalizedName(anyString())).thenReturn(true);

        CreateCategoryRequest request = new CreateCategoryRequest("Frutas", null, null);

        assertThatThrownBy(() -> categoryService.create(request))
                .isInstanceOf(DuplicateResourceException.class);
    }
}
