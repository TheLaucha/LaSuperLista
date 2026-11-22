package com.lasuperlista.catalog.repository;


import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import com.lasuperlista.catalog.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

  // Métodos de consulta personalizados si es necesario
  Optional <Category> findByNormalizedName(String normalizedName);
  boolean existsByNormalizedName(String normalizedName);
  
}

// Con `JpaRepository<Category, UUID>` ya tenemos `findAll()`, `findById()`, `save()`, `deleteById()`, etc. 
// Los dos métodos que agregamos los infiere Spring Data a partir del **nombre del método** (no hace falta escribir la query) — es la llamada "query derivation": `findByNormalizedName` → `SELECT * FROM categories WHERE normalized_name = ?`

