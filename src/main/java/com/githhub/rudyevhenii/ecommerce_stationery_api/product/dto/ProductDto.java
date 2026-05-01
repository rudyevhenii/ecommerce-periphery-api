package com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        int stockQuantity,
        UUID catalogId,
        String catalogName
) {
}