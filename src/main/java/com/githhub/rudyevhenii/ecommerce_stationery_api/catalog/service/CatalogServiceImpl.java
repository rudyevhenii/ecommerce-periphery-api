package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository.CatalogRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.mapper.CatalogMapper;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CatalogRepository catalogRepository;
    private final CatalogMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public CatalogResponseDto findCatalogById(UUID id) {
        CatalogEntity catalogEntity = findById(id);
        return mapper.toDto(catalogEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CatalogResponseDto> findAllCatalogs() {
        return catalogRepository.findAll().stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CatalogResponseDto createCatalog(CatalogRequestDto catalogRequestDto) {
        String name = catalogRequestDto.name();
        if (catalogRepository.existsByName(name)) {
            throw new ResourceAlreadyExistsException("Catalog already exists with name: %s"
                    .formatted(name));
        }

        CatalogEntity savedCatalog = catalogRepository.save(mapper.toEntity(catalogRequestDto));
        return mapper.toDto(savedCatalog);
    }

    @Override
    @Transactional
    public CatalogResponseDto updateCatalog(UUID id, CatalogRequestDto catalogRequestDto) {
        CatalogEntity catalogEntity = findById(id);

        mapper.toUpdateEntity(catalogRequestDto, catalogEntity);
        CatalogEntity updatedEntity = catalogRepository.save(catalogEntity);

        return mapper.toDto(updatedEntity);
    }

    @Override
    @Transactional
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
