package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto;

import java.util.UUID;

public record CatalogResponseDto(
        UUID id,
        String name,
        String description
) {
}
