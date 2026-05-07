package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DiscountType;

import java.math.BigDecimal;

public record OrderDiscountResponseDto(
        String discountName,
        DiscountType type,
        BigDecimal discountPercentage,
        BigDecimal amountSaved) {
}