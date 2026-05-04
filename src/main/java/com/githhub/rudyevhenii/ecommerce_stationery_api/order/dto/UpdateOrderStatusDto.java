package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusDto(
        @NotNull(message = "Delivery status is required")
        DeliveryStatus deliveryStatus
) {
}
