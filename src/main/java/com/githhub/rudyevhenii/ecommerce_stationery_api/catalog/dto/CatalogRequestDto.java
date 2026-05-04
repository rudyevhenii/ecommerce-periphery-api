package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CatalogRequestDto(
        @NotBlank(message = "Catalog name is required")
        @Size(min = 3, max = 100, message = "Catalog name must be between 3 and 100 characters")
        String name,

        @NotBlank(message = "Description is required")
        @Size(max = 500, message = "Description cannot exceed 500 characters")
        String description
) {
}
