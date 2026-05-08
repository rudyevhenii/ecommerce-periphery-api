package com.github.rudyevhenii.ecommerce_stationery_api.order.dto;

import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrderStatusDto {
    @NotNull(message = "Delivery status is required")
    private DeliveryStatus deliveryStatus;
}
