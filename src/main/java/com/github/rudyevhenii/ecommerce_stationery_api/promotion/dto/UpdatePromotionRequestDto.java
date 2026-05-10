package com.github.rudyevhenii.ecommerce_stationery_api.promotion.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record UpdatePromotionRequestDto(
        String name,
        BigDecimal discountPercentage,
        Instant startDate,
        Instant endDate,
        Boolean isActive
) {
}
