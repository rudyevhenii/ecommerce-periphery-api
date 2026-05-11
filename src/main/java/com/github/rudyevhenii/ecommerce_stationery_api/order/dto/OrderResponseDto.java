package com.github.rudyevhenii.ecommerce_stationery_api.order.dto;

import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponseDto(
        UUID id,
        UUID userId,
        String firstName,
        String lastName,
        Instant orderDate,
        BigDecimal subtotal,
        BigDecimal totalDiscount,
        BigDecimal totalAmount,
        String currency,
        DeliveryStatus deliveryStatus,
        String shippingAddress,
        List<OrderItemResponseDto> orderItems,
        List<OrderDiscountResponseDto> orderDiscounts) {
}