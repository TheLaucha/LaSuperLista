package com.lasuperlista.catalog.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lasuperlista.catalog.dto.category.CategoryResponse;
import com.lasuperlista.catalog.dto.category.CreateCategoryRequest;
import com.lasuperlista.catalog.dto.category.UpdateCategoryRequest;
import com.lasuperlista.catalog.service.CategoryService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController 
@RequestMapping ("/api/catalog/categories")
@Tag(name = "Categorías", description = "Consulta y gestión de categorías del catálogo")
public class CategoryController {
  private final CategoryService categoryService;

  public CategoryController(CategoryService categoryService) {
    this.categoryService = categoryService;
  }

  @GetMapping 
  public List<CategoryResponse> findAll(){
    return categoryService.findAll();
  }

  @PostMapping
  public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CreateCategoryRequest request){
    CategoryResponse created = categoryService.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PatchMapping("/{categoryId}")
  public CategoryResponse update(@PathVariable UUID categoryId, @RequestBody UpdateCategoryRequest request){
    return categoryService.update(categoryId, request);
  }

  @DeleteMapping("/{categoryId}")
  public ResponseEntity<Void> delete(@PathVariable UUID categoryId){
    categoryService.delete(categoryId);
    return ResponseEntity.noContent().build();
  }
}
