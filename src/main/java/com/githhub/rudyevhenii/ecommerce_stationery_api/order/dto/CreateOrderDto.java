package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record CreateOrderDto(
        @NotBlank(message = "Customer ID is required")
        UUID userId,

        @NotBlank(message = "Shipping address is required")
        String shippingAddress,

        @NotEmpty(message = "Order must contain at least one item")
        @Valid
        List<CreateOrderItemDto> items
) {
}