package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy.DiscountStrategy;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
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
            strategy.applyDiscount(order, user).forEach(
                    orderDiscount -> {
                        order.addAppliedDiscount(orderDiscount);
                        order.setTotalDiscount(order.getTotalDiscount().add(orderDiscount.getAmountSaved()));
                        order.setTotalAmount(order.getTotalAmount().subtract(orderDiscount.getAmountSaved()));
                    });
        }

        if (order.getTotalAmount().compareTo(BigDecimal.ZERO) < 0) {
            order.setTotalAmount(BigDecimal.ZERO);
        }
    }
}