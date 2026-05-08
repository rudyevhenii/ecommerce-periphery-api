package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy.DiscountStrategy;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.github.rudyevhenii.ecommerce_stationery_api.order.service.PricingServiceImplTest.TestResources.buildDiscountEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PricingServiceImplTest {

    @Test
    void givenNoStrategies_calculateAndApplyDiscounts_shouldSetTotalEqualToSubtotal() {
        PricingServiceImpl pricingService = new PricingServiceImpl(Collections.emptyList());
        OrderEntity order = TestResources.buildOrderEntity(new BigDecimal("100.00"));
        UserEntity user = new UserEntity();

        pricingService.calculateAndApplyDiscounts(order, user);

        assertThat(order.getTotalAmount()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(order.getTotalDiscount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(order.getOrderDiscounts()).isEmpty();
    }

    @Test
    void givenMultipleStrategies_calculateAndApplyDiscounts_shouldApplyDiscountsInCascade() {
        DiscountStrategy strat1 = mock(DiscountStrategy.class);
        DiscountStrategy strat2 = mock(DiscountStrategy.class);

        OrderDiscountEntity d1 = buildDiscountEntity(new BigDecimal("10.00"));
        OrderDiscountEntity d2 = buildDiscountEntity(new BigDecimal("5.00"));

        when(strat1.applyDiscount(any(), any())).thenReturn(List.of(d1));
        when(strat2.applyDiscount(any(), any())).thenReturn(List.of(d2));

        PricingServiceImpl pricingService = new PricingServiceImpl(Arrays.asList(strat1, strat2));
        OrderEntity order = TestResources.buildOrderEntity(new BigDecimal("100.00"));
        UserEntity user = new UserEntity();

        pricingService.calculateAndApplyDiscounts(order, user);

        assertThat(order.getTotalAmount()).isEqualByComparingTo(new BigDecimal("85.00"));
        assertThat(order.getTotalDiscount()).isEqualByComparingTo(new BigDecimal("15.00"));
        assertThat(order.getOrderDiscounts()).hasSize(2);
    }

    @Test
    void givenDiscountsExceedSubtotal_calculateAndApplyDiscounts_shouldSetTotalAmountToZero() {
        DiscountStrategy strat1 = mock(DiscountStrategy.class);
        OrderDiscountEntity massiveDiscount = buildDiscountEntity(new BigDecimal("200.00"));

        when(strat1.applyDiscount(any(), any())).thenReturn(List.of(massiveDiscount));

        PricingServiceImpl pricingService = new PricingServiceImpl(List.of(strat1));
        OrderEntity order = TestResources.buildOrderEntity(new BigDecimal("100.00"));

        pricingService.calculateAndApplyDiscounts(order, new UserEntity());

        assertThat(order.getTotalDiscount()).isEqualByComparingTo(new BigDecimal("200.00"));
        assertThat(order.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    static class TestResources {
        public static OrderEntity buildOrderEntity(BigDecimal subtotal) {
            OrderEntity order = new OrderEntity();
            order.setSubtotal(subtotal);
            order.setTotalAmount(BigDecimal.ZERO);
            order.setTotalDiscount(BigDecimal.ZERO);
            order.setOrderDiscounts(new ArrayList<>());
            return order;
        }

        public static OrderDiscountEntity buildDiscountEntity(BigDecimal amountSaved) {
            return OrderDiscountEntity.builder()
                    .amountSaved(amountSaved)
                    .build();
        }
    }
}
