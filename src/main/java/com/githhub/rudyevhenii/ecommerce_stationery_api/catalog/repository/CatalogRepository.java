package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CatalogRepository extends JpaRepository<CatalogEntity, UUID> {

    boolean existsByName(String name);
}
