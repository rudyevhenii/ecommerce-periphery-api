package com.github.rudyevhenii.ecommerce_stationery_api.promotion.dto;

import jakarta.validation.constraints.NotNull;

public record ChangePromotionStatusRequestDto(
        @NotNull(message = "Status is required")
        Boolean isActive
) {
}
