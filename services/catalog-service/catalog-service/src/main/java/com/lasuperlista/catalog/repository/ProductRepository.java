package com.lasuperlista.catalog.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lasuperlista.catalog.entity.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public interface ProductRepository extends JpaRepository<Product, UUID> {
  
  @EntityGraph (attributePaths = "category")
  Optional<Product> findByNormalizedName(String normalizedName);

  @EntityGraph (attributePaths = "category")
  List<Product> findByActiveTrueOrderByNameAsc();

  @EntityGraph (attributePaths = "category")
  List<Product> findByActiveTrueAndNormalizedNameContainingOrderByNameAsc(String normalizedQuery);

  @EntityGraph (attributePaths = "category")
  Optional<Product> findWithCategoryById(UUID id);
}

// @EntityGraph(attributePaths = "category") hace un JOIN en la misma consulta
// para traer 'category' ya cargada junto con el/los Product:
// 1) Evita hacer consultas extra dentro de bucles al leer product.getCategory() (problema N+1).
// 2) Evita LazyInitializationException si se lee product.getCategory() fuera de la transacción.
// Se pone aquí y no EAGER en la entidad para cargar 'category' solo en los métodos que la necesitan.
