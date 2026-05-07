package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionType;

import java.math.BigDecimal;
import java.time.Instant;

public record UpdatePromotionRequestDto(
        String name,
        PromotionType type,
        BigDecimal discountPercentage,
        Instant startDate,
        Instant endDate,
        Boolean isActive
) {
}
