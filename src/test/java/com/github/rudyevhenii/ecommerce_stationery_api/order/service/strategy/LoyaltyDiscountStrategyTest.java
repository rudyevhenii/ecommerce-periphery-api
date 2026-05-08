package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy.LoyaltyDiscountStrategyTest.TestResources.buildUser;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class LoyaltyDiscountStrategyTest {

    @InjectMocks
    private LoyaltyDiscountStrategy loyaltyDiscountStrategy;

    @Test
    void givenStandardTier_applyDiscount_shouldReturnEmptyList() {
        OrderEntity order = new OrderEntity();
        UserEntity user = buildUser(LoyaltyTier.STANDARD);

        List<OrderDiscountEntity> result = loyaltyDiscountStrategy.applyDiscount(order, user);

        assertThat(result).isEmpty();
    }

    @Test
    void givenBronzeTier_applyDiscount_shouldCalculateCorrectDiscount() {
        OrderEntity order = new OrderEntity();
        order.setTotalAmount(new BigDecimal("200.00"));
        UserEntity user = buildUser(LoyaltyTier.BRONZE);

        List<OrderDiscountEntity> result = loyaltyDiscountStrategy.applyDiscount(order, user);

        assertThat(result).hasSize(1);
        OrderDiscountEntity discount = result.get(0);

        assertThat(discount.getAmountSaved()).isEqualByComparingTo(new BigDecimal("10.00"));
        assertThat(discount.getType()).isEqualTo(DiscountType.LOYALTY);
        assertThat(discount.getDiscountName()).contains("BRONZE");
    }

    static class TestResources {
        public static UserEntity buildUser(LoyaltyTier tier) {
            UserEntity user = new UserEntity();
            user.setLoyaltyTier(tier);
            return user;
        }
    }
}
