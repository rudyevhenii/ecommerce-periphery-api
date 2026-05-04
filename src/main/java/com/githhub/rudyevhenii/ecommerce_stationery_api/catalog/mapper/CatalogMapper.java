package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.mapper;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CatalogMapper {

    CatalogEntity toEntity(CatalogRequestDto request);

    CatalogResponseDto toDto(CatalogEntity catalog);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateEntity(CatalogRequestDto request, @MappingTarget CatalogEntity entity);
}
