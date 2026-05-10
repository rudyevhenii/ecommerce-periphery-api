package com.github.rudyevhenii.ecommerce_stationery_api.user.dto;

import com.github.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;

import java.util.List;
import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String email,
        String firstName,
        String lastName,
        List<String> roles,
        LoyaltyTier loyaltyTier
) {
}
