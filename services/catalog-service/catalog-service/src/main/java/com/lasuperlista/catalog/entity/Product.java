package com.lasuperlista.catalog.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name = "products")
@Getter 
@Setter 
public class Product {
  @Id 
  @GeneratedValue 
  private UUID id;

  @Column (nullable = false, length = 150)
  private String name;

  @Column(name="normalized_name", nullable = false, length = 150)
  private String normalizedName;

  @ManyToOne (fetch = FetchType.LAZY, optional = false)
  @JoinColumn (name = "category_id", nullable = false)
  private Category category;

  @Column(name="is_active", nullable = false)
  private boolean active;

  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;


  protected Product() {
    // Requerido por JPA
  }

  public Product(String name, String normalizedName, Category category) {
    this.name = name;
    this.normalizedName = normalizedName;
    this.category = category;
  }

  @PrePersist 
  void onCreate() {
    Instant now = Instant.now();
    this.createdAt = now;
    this.updatedAt = now;
  }

  @PreUpdate 
  void onUpdate() {
    this.updatedAt = Instant.now();
  }


}
