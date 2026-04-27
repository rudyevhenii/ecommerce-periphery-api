package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;

import java.util.List;
import java.util.UUID;

public interface CatalogService {

    CatalogResponseDto findCatalogById(UUID id);

    List<CatalogResponseDto> findAllCatalogs();

    CatalogResponseDto createCatalog(CatalogRequestDto catalogRequestDto);

    CatalogResponseDto updateCatalog(UUID id, CatalogRequestDto catalogRequestDto);

    void deleteCatalog(UUID id);
}
