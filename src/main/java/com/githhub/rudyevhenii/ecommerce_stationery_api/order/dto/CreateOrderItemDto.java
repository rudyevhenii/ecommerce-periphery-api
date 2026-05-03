package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateOrderItemDto(
        @NotBlank(message = "Product ID is required")
        UUID productId,

        @NotBlank(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        Integer quantity
) {
}
