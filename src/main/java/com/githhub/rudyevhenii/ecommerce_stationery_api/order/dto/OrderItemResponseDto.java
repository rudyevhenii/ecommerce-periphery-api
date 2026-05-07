package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponseDto(
        UUID productId,
        String productName,
        Integer quantity,
        BigDecimal priceAtPurchase
) {
}