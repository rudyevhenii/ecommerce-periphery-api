package com.githhub.rudyevhenii.ecommerce_stationery_api.order.mapper;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderDiscountResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderItemResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    OrderResponseDto toDto(OrderEntity entity);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    OrderItemResponseDto toOrderItemDto(OrderItemEntity entity);

    OrderDiscountResponseDto toOrderDiscountDto(OrderDiscountEntity entity);
}
