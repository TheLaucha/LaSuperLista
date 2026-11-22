package com.lasuperlista.catalog.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lasuperlista.catalog.dto.product.CreateProductRequest;
import com.lasuperlista.catalog.dto.product.CreateProductResult;
import com.lasuperlista.catalog.dto.product.ProductResponse;
import com.lasuperlista.catalog.dto.product.UpdateProductRequest;
import com.lasuperlista.catalog.entity.Category;
import com.lasuperlista.catalog.entity.Product;
import com.lasuperlista.catalog.exception.ResourceNotFoundException;
import com.lasuperlista.catalog.mapper.ProductMapper;
import com.lasuperlista.catalog.repository.CategoryRepository;
import com.lasuperlista.catalog.repository.ProductRepository;
import com.lasuperlista.catalog.util.NameNormalizer;


@Service 
public class ProductService {
  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;
  private final ProductMapper productMapper;  

  public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ProductMapper productMapper) {
    this.productRepository = productRepository;
    this.categoryRepository = categoryRepository;
    this.productMapper = productMapper;
  }

  @Transactional (readOnly = true)
  public List<ProductResponse> search(String query){
    String normalizedQuery = NameNormalizer.normalize(query);
    
    List<Product> products = (normalizedQuery == null || normalizedQuery.isBlank()) 
      ? productRepository.findByActiveTrueOrderByNameAsc() 
      : productRepository.findByActiveTrueAndNormalizedNameContainingOrderByNameAsc(normalizedQuery);

    return products.stream().map( product -> productMapper.toResponse(product) ).toList();
  }

  @Transactional (readOnly = true)
  public ProductResponse findById(UUID productId){
    Product product = productRepository.findWithCategoryById(productId)
    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado" + productId));

    return productMapper.toResponse(product);
  }

  @Transactional 
  public CreateProductResult create(CreateProductRequest request){
    String normalizedName = NameNormalizer.normalize(request.name());

    var existing = productRepository.findByNormalizedName(normalizedName);
    if (existing.isPresent()){
      Product product = existing.get();
      if (!product.isActive()){
        product.setActive(true);
      }
      return new CreateProductResult(productMapper.toResponse(product), false);
    }

    Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Categoría no encontrada: " + request.categoryId()));

    Product saved = productRepository.save(new Product(request.name().trim(), normalizedName, category));

    return new CreateProductResult(productMapper.toResponse(saved), true);

  }

  @Transactional 
  public ProductResponse update(UUID productId, UpdateProductRequest request){
    Product product = productRepository.findWithCategoryById(productId)
    .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + productId));

    if (request.name() != null && !request.name().isBlank()){
      String normalizedName = NameNormalizer.normalize(request.name());

      productRepository.findByNormalizedName(normalizedName).ifPresent(existing -> {
        if (!existing.getId().equals(productId)){
          throw new IllegalArgumentException("Ya existe un producto con el mismo nombre: " + request.name());
        }
      });

      product.setName(request.name().trim());
      product.setNormalizedName(normalizedName);
    }

    if (request.categoryId() != null){
      Category category = categoryRepository.findById(request.categoryId())
                      .orElseThrow(() -> new ResourceNotFoundException(
                              "Categoría no encontrada: " + request.categoryId()));
      product.setCategory(category);
    }

    product.setActive(request.isActive());
    return productMapper.toResponse(product);
  }
}
