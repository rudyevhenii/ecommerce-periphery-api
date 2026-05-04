package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponseDto(
        UUID id,
        UUID productId,
        Integer quantity,
        BigDecimal priceAtPurchase
) {
}