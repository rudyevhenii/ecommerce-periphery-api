package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.service.impl;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.mapper.CatalogMapper;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository.CatalogRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.service.CatalogService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceAlreadyExistsException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CatalogRepository catalogRepository;
    private final CatalogMapper mapper;
    private final GeneratorUtils generatorUtils;

    @Override
    public CatalogResponseDto findCatalogById(UUID id) {
        CatalogEntity catalogEntity = findById(id);
        return mapper.toDto(catalogEntity);
    }

    @Override
    public List<CatalogResponseDto> findAllCatalogs() {
        return catalogRepository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public CatalogResponseDto createCatalog(CatalogRequestDto catalogRequestDto) {
        String name = catalogRequestDto.getName();
        if (catalogRepository.existsByName(name)) {
            throw new ResourceNotFoundException("Catalog already exists with name: %s"
                    .formatted(name));
        }

        CatalogEntity savedCatalog = catalogRepository.save(mapper.toEntity(catalogRequestDto, generatorUtils));
        return mapper.toDto(savedCatalog);
    }

    @Override
    public CatalogResponseDto updateCatalog(UUID id, CatalogRequestDto catalogRequestDto) {
        CatalogEntity catalogEntity = findById(id);

        mapper.toUpdateEntity(catalogRequestDto, catalogEntity, generatorUtils);
        CatalogEntity updatedEntity = catalogRepository.save(catalogEntity);

        return mapper.toDto(updatedEntity);
    }

    @Override
    public void deleteCatalog(UUID id) {
        CatalogEntity catalogEntity = findById(id);
        catalogRepository.delete(catalogEntity);
    }

    private CatalogEntity findById(UUID id) {
        return catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceAlreadyExistsException("Catalog does not exists with id: %s"
                        .formatted(id)));
    }
}
