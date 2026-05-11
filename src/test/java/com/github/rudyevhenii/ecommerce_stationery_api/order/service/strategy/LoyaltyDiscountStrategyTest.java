package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.Address;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.Money;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class LoyaltyDiscountStrategyTest {

    @InjectMocks
    private LoyaltyDiscountStrategy loyaltyDiscountStrategy;

    @Test
    void givenStandardTier_applyDiscount_shouldReturnEmptyList() {
        OrderEntity order = OrderEntity.create(new UserEntity(), new Address("123 Test Ave"));
        UserEntity user = TestResources.buildUser(LoyaltyTier.STANDARD);

        List<OrderDiscountEntity> result = loyaltyDiscountStrategy.applyDiscount(order, user);

        assertThat(result).isEmpty();
    }

    @Test
    void givenBronzeTier_applyDiscount_shouldCalculateCorrectDiscount() {
        OrderEntity order = OrderEntity.create(new UserEntity(), new Address("123 Test Ave"));

        ReflectionTestUtils.setField(order, "totalAmount", new Money(new BigDecimal("200.00"), "USD"));

        UserEntity user = TestResources.buildUser(LoyaltyTier.BRONZE);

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
