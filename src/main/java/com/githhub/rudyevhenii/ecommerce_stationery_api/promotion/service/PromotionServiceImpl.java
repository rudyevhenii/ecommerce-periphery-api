package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.repository.CatalogRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.InvalidPromotionConfigurationException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceAlreadyExistsException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.ChangePromotionStatusRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.CreatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.PromotionResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.UpdatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.mapper.PromotionMapper;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromotionServiceImpl implements PromotionService {

    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;
    private final CatalogRepository catalogRepository;
    private final GeneratorUtils generator;

    @Override
    @Transactional
    public PromotionResponseDto createPromotion(CreatePromotionRequestDto dto) {
        checkRequestValid(dto);
        validatePromotionDoesNotExist(dto.name());

        PromotionEntity entity = promotionMapper.toEntity(dto);

        if (dto.catalogId() != null) {
            CatalogEntity catalog = findCatalogById(dto.catalogId());
            entity.setCatalog(catalog);
        }

        return promotionMapper.toDto(promotionRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public PromotionResponseDto getPromotionById(UUID id) {
        return promotionMapper.toDto(findPromotionById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionResponseDto> getAllPromotions() {
        return promotionRepository.findAll().stream()
                .map(promotionMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PromotionResponseDto> getActivePromotions() {
        return promotionRepository.findActivePromotions(generator.now()).stream()
                .map(promotionMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public PromotionResponseDto updatePromotion(UUID id, UpdatePromotionRequestDto dto) {
        PromotionEntity promotion = findPromotionById(id);
        promotionMapper.toUpdateEntity(dto, promotion);

        return promotionMapper.toDto(promotion);
    }

    @Override
    @Transactional
    public void changePromotionStatus(UUID id, ChangePromotionStatusRequestDto dto) {
        PromotionEntity promotion = findPromotionById(id);
        promotion.setIsActive(dto.isActive());
    }

    @Override
    @Transactional
    public void deletePromotion(UUID id) {
        PromotionEntity promotion = findPromotionById(id);
        promotionRepository.delete(promotion);
    }

    private void validatePromotionDoesNotExist(String name) {
        if (promotionRepository.existsByName(name)) {
            throw new ResourceAlreadyExistsException("Promotion already exists with name: %s"
                    .formatted(name));
        }
    }

    private void checkRequestValid(CreatePromotionRequestDto dto) {
        if (dto.catalogId() == null && dto.type().equals(PromotionType.CATEGORY_BASED)) {
            throw new InvalidPromotionConfigurationException(
                    "For a category-based promotion, you must specify the catalog ID"
            );
        }
        if (dto.catalogId() != null && dto.type().equals(PromotionType.TIME_BASED)) {
            throw new InvalidPromotionConfigurationException(
                    "For a time-based promotion, the catalog ID must be null."
            );
        }
    }

    private CatalogEntity findCatalogById(UUID id) {
        return catalogRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog does not exist with id: %s"
                        .formatted(id)));
    }

    private PromotionEntity findPromotionById(UUID id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Promotion does not exist with id: %s"
                        .formatted(id)));
    }
}
