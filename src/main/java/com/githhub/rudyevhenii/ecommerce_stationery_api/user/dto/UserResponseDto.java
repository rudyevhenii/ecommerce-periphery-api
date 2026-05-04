package com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto;

import java.util.UUID;

public record UserResponseDto(
        UUID id,
        String email,
        String firstName,
        String lastName,
        String role
) {
}
