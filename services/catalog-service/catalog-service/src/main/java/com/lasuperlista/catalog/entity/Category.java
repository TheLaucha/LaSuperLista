package com.lasuperlista.catalog.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity 
@Table (name="categories")
@Getter 
@Setter 
public class Category {
  @Id 
  @GeneratedValue 
  private UUID id;
  
  @Column (nullable = false, length = 100)
  private String name;

  @Column (nullable = false, length = 100)
  private String normalized_name;

  @Column (length=7)
  private String color;

  @Column (length=50)
  private String icon;

  @Column (name="is_default", nullable = false)
  private boolean isDefault = false;

  @Column (name="created_at", nullable = false, updatable = false)
  private Instant createdAt;
  
  @Column (name="updated_at", nullable = false)
  private Instant updatedAt;

  protected Category() {
    // Requerido por JPA
  }

  public Category(String name, String normalizedName, String color, String icon) {
    this.name = name;
    this.normalized_name = normalizedName;
    this.color = color;
    this.icon = icon;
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

  // Getters y setters generados por Lombok (@Getter y @Setter)

}
