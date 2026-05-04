package com.githhub.rudyevhenii.ecommerce_stationery_api.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    List<ProductEntity> findByCatalogId(UUID catalogId);

    boolean existsByName(String name);
}