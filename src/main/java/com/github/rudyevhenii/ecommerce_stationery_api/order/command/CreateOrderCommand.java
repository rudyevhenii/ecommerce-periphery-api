package com.github.rudyevhenii.ecommerce_stationery_api.order.command;

import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderItemDto;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record CreateOrderCommand(
        UUID userId,
        String shippingAddress,
        List<CreateOrderItemDto> items
) {
}
