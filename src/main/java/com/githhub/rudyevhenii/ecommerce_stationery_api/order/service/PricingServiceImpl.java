package com.githhub.rudyevhenii.ecommerce_stationery_api.order.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.strategy.DiscountStrategy;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private final List<DiscountStrategy> discountStrategies;

    @Override
    public void calculateAndApplyDiscounts(OrderEntity order, UserEntity user) {
        order.setTotalAmount(order.getSubtotal());
        order.setTotalDiscount(BigDecimal.ZERO);

        for (DiscountStrategy strategy : discountStrategies) {
            strategy.applyDiscount(order, user).ifPresent(discount -> {
                order.addAppliedDiscount(discount);
                order.setTotalDiscount(order.getTotalDiscount().add(discount.getAmountSaved()));
                order.setTotalAmount(order.getTotalAmount().subtract(discount.getAmountSaved()));
            });
        }

        if (order.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
            order.setTotalAmount(BigDecimal.ZERO);
        }
    }
}