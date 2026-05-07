package com.githhub.rudyevhenii.ecommerce_stationery_api.order.strategy;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;

import java.math.BigDecimal;
import java.util.Optional;

public interface DiscountStrategy {
    BigDecimal PERCENTAGE_MULTIPLIER = new BigDecimal("100");

    Optional<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user);
}
