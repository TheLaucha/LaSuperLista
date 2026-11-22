package com.lasuperlista.catalog.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lasuperlista.catalog.dto.product.CreateProductRequest;
import com.lasuperlista.catalog.dto.product.CreateProductResult;
import com.lasuperlista.catalog.dto.product.ProductResponse;
import com.lasuperlista.catalog.dto.product.UpdateProductRequest;
import com.lasuperlista.catalog.service.ProductService;

import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.tags.Tag;



@RestController
@RequestMapping ("/api/catalog/products")
@Tag(name = "Productos", description = "Búsqueda y gestión del catálogo de productos")
public class ProductController {
  private final ProductService productService;

  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping
  public List<ProductResponse> search(@RequestParam (required = false) String query){
      return productService.search(query);
  }

  @GetMapping("/{productId}")
  public ProductResponse findById(@PathVariable UUID productId) {
      return productService.findById(productId);
  }

  @PostMapping
  public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
    CreateProductResult result = productService.create(request);
    HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;
    return ResponseEntity.status(status).body(result.product());
  }

  @PatchMapping("/{productId}")
  public ProductResponse update(@PathVariable UUID productId, @Valid @RequestBody UpdateProductRequest request) {
    return productService.update(productId, request);
  }
  
  
}