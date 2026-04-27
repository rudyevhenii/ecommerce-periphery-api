package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CatalogRepository extends JpaRepository<CatalogEntity, UUID> {

    Optional<CatalogEntity> findByName(String name);

    boolean existsByName(String name);
}
