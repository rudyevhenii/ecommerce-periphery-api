package com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemResponseDto {
    private UUID id;
    private UUID productId;
    private Integer quantity;
    private BigDecimal priceAtPurchase;
}