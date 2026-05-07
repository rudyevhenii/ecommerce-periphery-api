package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreatePromotionRequestDto(
        @NotBlank(message = "Name is required")
        String name,

        @NotNull(message = "Type is required")
        PromotionType type,

        @NotNull(message = "Discount percentage is required")
        @DecimalMin(value = "1", message = "Discount should be at least 1%")
        @DecimalMax(value = "100", message = "Discount should be at most 100%")
        BigDecimal discountPercentage,

        @NotNull(message = "Start date is required")
        @FutureOrPresent
        Instant startDate,

        @NotNull(message = "Start date is required")
        @Future
        Instant endDate,
        UUID catalogId,
        Boolean isActive
) {
}
