package com.lasuperlista.product;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.lasuperlista.catalog.dto.product.CreateProductRequest;
import com.lasuperlista.catalog.dto.product.CreateProductResult;
import com.lasuperlista.catalog.dto.product.ProductResponse;
import com.lasuperlista.catalog.entity.Category;
import com.lasuperlista.catalog.entity.Product;
import com.lasuperlista.catalog.exception.ResourceNotFoundException;
import com.lasuperlista.catalog.mapper.ProductMapper;
import com.lasuperlista.catalog.repository.CategoryRepository;
import com.lasuperlista.catalog.repository.ProductRepository;
import com.lasuperlista.catalog.service.ProductService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

@ExtendWith (MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;

    @Test
    void reusesExistingProductInsteadOfCreatingDuplicate() {
        Category category = new Category("Desayuno y merienda", "desayuno y merienda", null, null);
        Product existing = new Product("Café molido", "cafe molido", category);
        ProductResponse response = new ProductResponse(
                UUID.randomUUID(), "Café molido", "cafe molido",
                UUID.randomUUID(), "Desayuno y merienda", true, null, null);

        when(productRepository.findByNormalizedName("cafe molido")).thenReturn(Optional.of(existing));
        when(productMapper.toResponse(existing)).thenReturn(response);

        CreateProductResult result = productService.create(
                new CreateProductRequest("  CAFÉ   molido ", UUID.randomUUID()));

        assertThat(result.created()).isFalse();
        assertThat(result.product()).isEqualTo(response);
        verify(productRepository, never()).save(any());
    }

    @Test
    void failsWhenCategoryDoesNotExist() {
        UUID categoryId = UUID.randomUUID();
        when(productRepository.findByNormalizedName("te")).thenReturn(Optional.empty());
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.create(new CreateProductRequest("Té", categoryId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
