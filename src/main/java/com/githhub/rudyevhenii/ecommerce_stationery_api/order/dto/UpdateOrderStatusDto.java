package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import jakarta.validation.constraints.NotBlank;

public record UpdateOrderStatusDto(
        @NotBlank(message = "Delivery status is required")
        DeliveryStatus deliveryStatus
) {
}
