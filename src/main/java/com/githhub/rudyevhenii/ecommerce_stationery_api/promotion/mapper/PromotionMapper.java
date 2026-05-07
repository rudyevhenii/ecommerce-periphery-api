package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.mapper;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.CreatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.PromotionResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.UpdatePromotionRequestDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PromotionMapper {

    PromotionEntity toEntity(CreatePromotionRequestDto dto);

    PromotionResponseDto toDto(PromotionEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateEntity(UpdatePromotionRequestDto dto, @MappingTarget PromotionEntity entity);
}
