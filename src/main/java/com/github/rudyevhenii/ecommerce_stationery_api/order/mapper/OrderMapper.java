package com.github.rudyevhenii.ecommerce_stationery_api.order.mapper;

import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderDiscountResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderItemResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "shippingAddress", source = "shippingAddress.fullAddress")
    @Mapping(target = "subtotal", source = "subtotal.amount")
    @Mapping(target = "totalDiscount", source = "totalDiscount.amount")
    @Mapping(target = "totalAmount", source = "totalAmount.amount")
    @Mapping(target = "currency", source = "totalAmount.currency")
    OrderResponseDto toDto(OrderEntity entity);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "priceAtPurchase", source = "priceAtPurchase.amount")
    OrderItemResponseDto toOrderItemDto(OrderItemEntity entity);

    OrderDiscountResponseDto toOrderDiscountDto(OrderDiscountEntity entity);
}