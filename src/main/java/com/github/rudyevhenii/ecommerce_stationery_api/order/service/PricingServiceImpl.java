package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.order.Money;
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
        String currency = order.getSubtotal().getCurrency();
        order.applyDiscounts(order.getSubtotal(), new Money(BigDecimal.ZERO, currency));

        for (DiscountStrategy strategy : discountStrategies) {
            strategy.applyDiscount(order, user).forEach(orderDiscount -> {
                order.addAppliedDiscount(orderDiscount);

                Money discountAmount = new Money(orderDiscount.getAmountSaved(), currency);

                BigDecimal potentialTotal = order.getTotalAmount().getAmount().subtract(discountAmount.getAmount());

                if (potentialTotal.compareTo(BigDecimal.ZERO) < 0) {
                    potentialTotal = BigDecimal.ZERO;
                }

                Money newTotal = new Money(potentialTotal, currency);
                Money newDiscount = order.getTotalDiscount().add(discountAmount);

                order.applyDiscounts(newTotal, newDiscount);
            });
        }
    }
}