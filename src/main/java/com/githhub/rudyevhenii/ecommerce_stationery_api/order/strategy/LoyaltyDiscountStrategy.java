package com.githhub.rudyevhenii.ecommerce_stationery_api.order.strategy;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@Order(2)
public class LoyaltyDiscountStrategy implements DiscountStrategy {

    private static final String DISCOUNT_NAME = "Loyalty tier: %s, discount: -%s%%";
    private static final BigDecimal PERCENTAGE_MULTIPLIER = new BigDecimal("100");

    @Override
    public Optional<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user) {
        LoyaltyTier loyaltyTier = user.getLoyaltyTier();

        if (loyaltyTier == LoyaltyTier.STANDARD) {
            return Optional.empty();
        }

        BigDecimal currentTotal = order.getTotalAmount();
        BigDecimal discountAmount = currentTotal.multiply(loyaltyTier.getDiscountMultiplier());

        OrderDiscountEntity discountEntity = buildDiscountEntity(order, loyaltyTier, discountAmount);

        return Optional.of(discountEntity);
    }

    private OrderDiscountEntity buildDiscountEntity(OrderEntity order, LoyaltyTier loyaltyTier,
                                                    BigDecimal discountAmount) {
        BigDecimal displayPercentage = loyaltyTier.getDiscountMultiplier().multiply(PERCENTAGE_MULTIPLIER);

        return OrderDiscountEntity.builder()
                .discountName(String.format(DISCOUNT_NAME, loyaltyTier.name(),
                        displayPercentage.stripTrailingZeros().toPlainString()))
                .type(DiscountType.LOYALTY)
                .discountPercentage(displayPercentage)
                .amountSaved(discountAmount)
                .order(order)
                .build();
    }
}