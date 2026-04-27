package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.mapper;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CatalogMapper {

    @Mapping(target = "createdAt", expression = "java(utils.now())")
    CatalogEntity toEntity(CatalogRequestDto request, GeneratorUtils utils);

    CatalogResponseDto toDto(CatalogEntity catalog);

    @Mapping(target = "updatedAt", expression = "java(utils.now())")
    void toUpdateEntity(CatalogRequestDto request, CatalogEntity entity, GeneratorUtils utils);
}
