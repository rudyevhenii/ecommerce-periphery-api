package com.githhub.rudyevhenii.ecommerce_stationery_api.product.mapper;

import com.githhub.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.CreateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.ProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.UpdateProductDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProductMapper {

    ProductEntity toEntity(CreateProductDto dto);

    @Mapping(source = "catalog.id", target = "catalogId")
    @Mapping(source = "catalog.name", target = "catalogName")
    ProductDto toDto(ProductEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateEntity(UpdateProductDto request, @MappingTarget ProductEntity entity);
}