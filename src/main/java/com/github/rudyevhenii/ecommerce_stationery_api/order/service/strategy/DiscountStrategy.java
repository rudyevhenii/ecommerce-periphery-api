package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public interface DiscountStrategy {
    int PERCENT_TO_MULTIPLIER_SHIFT = 2;

    List<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user);

    default BigDecimal calculateDiscount(BigDecimal currentAmount, BigDecimal percentage) {
        return currentAmount.multiply(percentage).setScale(2, RoundingMode.HALF_UP);
    }

    default BigDecimal toMultiplier(BigDecimal percentage) {
        return percentage.movePointLeft(PERCENT_TO_MULTIPLIER_SHIFT);
    }
}
