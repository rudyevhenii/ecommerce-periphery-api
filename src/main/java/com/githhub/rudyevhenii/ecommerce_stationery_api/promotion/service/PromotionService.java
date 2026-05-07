package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.ChangePromotionStatusRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.CreatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.PromotionResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.UpdatePromotionRequestDto;

import java.util.List;
import java.util.UUID;

public interface PromotionService {

    PromotionResponseDto createPromotion(CreatePromotionRequestDto dto);

    PromotionResponseDto getPromotionById(UUID id);

    List<PromotionResponseDto> getAllPromotions();

    List<PromotionResponseDto> getActivePromotions();

    PromotionResponseDto updatePromotion(UUID id, UpdatePromotionRequestDto dto);

    void changePromotionStatus(UUID id, ChangePromotionStatusRequestDto dto);

    void deletePromotion(UUID id);
}
