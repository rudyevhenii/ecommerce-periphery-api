package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Component
@Order(3)
public class LoyaltyDiscountStrategy implements DiscountStrategy {

    private static final String DISCOUNT_NAME = "Loyalty Tier: %s (-%s%%)";

    @Override
    public List<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user) {
        LoyaltyTier loyaltyTier = user.getLoyaltyTier();

        if (loyaltyTier.equals(LoyaltyTier.STANDARD)) {
            return Collections.emptyList();
        }

        BigDecimal currentTotal = order.getTotalAmount().getAmount();
        BigDecimal percentage = toMultiplier(loyaltyTier.getDiscountMultiplier());
        BigDecimal discountAmount = calculateDiscount(currentTotal, percentage);

        OrderDiscountEntity discountEntity = buildDiscountEntity(order, loyaltyTier, discountAmount);

        return List.of(discountEntity);
    }

    private OrderDiscountEntity buildDiscountEntity(OrderEntity order, LoyaltyTier loyaltyTier,
                                                    BigDecimal discountAmount) {
        BigDecimal percentage = loyaltyTier.getDiscountMultiplier();

        return OrderDiscountEntity.builder()
                .discountName(String.format(DISCOUNT_NAME, loyaltyTier.name(),
                        percentage.stripTrailingZeros().toPlainString()))
                .type(DiscountType.LOYALTY)
                .discountPercentage(percentage)
                .amountSaved(discountAmount)
                .order(order)
                .build();
    }
}