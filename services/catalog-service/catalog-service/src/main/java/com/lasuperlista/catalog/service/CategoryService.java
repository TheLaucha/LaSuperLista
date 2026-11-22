package com.lasuperlista.catalog.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lasuperlista.catalog.dto.category.CategoryResponse;
import com.lasuperlista.catalog.dto.category.CreateCategoryRequest;
import com.lasuperlista.catalog.dto.category.UpdateCategoryRequest;
import com.lasuperlista.catalog.entity.Category;
import com.lasuperlista.catalog.exception.DuplicateResourceException;
import com.lasuperlista.catalog.exception.ResourceInUseException;
import com.lasuperlista.catalog.exception.ResourceNotFoundException;
import com.lasuperlista.catalog.mapper.CategoryMapper;
import com.lasuperlista.catalog.repository.CategoryRepository;
import com.lasuperlista.catalog.util.NameNormalizer;


@Service 
public class CategoryService {
  private final CategoryRepository categoryRepository;
  private final CategoryMapper categoryMapper;

  public CategoryService(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
    this.categoryRepository = categoryRepository;
    this.categoryMapper = categoryMapper;
  }

  @Transactional (readOnly = true)
  public List<CategoryResponse> findAll(){
    return categoryRepository.findAll().stream()
      .map(category -> categoryMapper.toResponse(category))
      .toList();
  }

  @Transactional 
  public CategoryResponse create(CreateCategoryRequest request){
    String normalizedName = NameNormalizer.normalize(request.name());

    if (categoryRepository.existsByNormalizedName(normalizedName)) {
      throw new DuplicateResourceException("Ya existe una categoria con el nombre: " + request.name());
    }

    Category category = new Category(request.name(), normalizedName, request.color(), request.icon());
    Category saved = categoryRepository.save(category);

    return categoryMapper.toResponse(saved);
  }

  @Transactional 
  public CategoryResponse update(UUID categoryId, UpdateCategoryRequest request){
    Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada" + categoryId));

    if (request.name() != null && !request.name().isBlank()){
      String normalizedName = NameNormalizer.normalize(request.name());

      categoryRepository.findByNormalizedName(normalizedName).ifPresent(existing -> {
        if (!existing.getId().equals(categoryId)){
          throw new DuplicateResourceException("Ya existe otra categoria con este nombre: " + request.name());
        }
      });

      category.setName(request.name());
      category.setNormalizedName(normalizedName);
    }

    if (request.color() != null){
      category.setColor(request.color());
    }

    if (request.icon() != null){
      category.setIcon(request.icon());
    }

    return categoryMapper.toResponse(category);

    // no hace falta category_repository.save(): dentro de un método @Transactional,
  // Hibernate detecta los cambios sobre una entidad ya cargada (ésta vino de
  // findById en la misma transacción) y genera el UPDATE solo, al hacer commit
  }

  @Transactional 
  public void delete (UUID categoryId){
    Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new ResourceNotFoundException("Categoria no encontrada: " + categoryId));

    try {
      categoryRepository.delete(category);
      categoryRepository.flush(); // Fuerza el delete ahora, para capturar la FK violation aca mismo
    } catch (Exception e) {
      throw new ResourceInUseException("No se puede eliminar la categoria: hay productos asociados a ella.");
    }
  }

  

}
