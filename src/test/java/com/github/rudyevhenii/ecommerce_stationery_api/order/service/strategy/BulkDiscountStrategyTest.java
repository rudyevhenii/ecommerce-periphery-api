package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.Address;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class BulkDiscountStrategyTest {

    @InjectMocks
    private BulkDiscountStrategy bulkDiscountStrategy;

    @Test
    void givenQuantityBelowOrEqualThreshold_applyDiscount_shouldReturnEmptyList() {
        OrderEntity order = TestResources.buildOrderWithItems(50, new BigDecimal("10.00"));
        UserEntity user = new UserEntity();

        List<OrderDiscountEntity> result = bulkDiscountStrategy.applyDiscount(order, user);

        assertThat(result).isEmpty();
    }

    @Test
    void givenQuantityAboveThreshold_applyDiscount_shouldCalculateCorrectDiscount() {
        OrderEntity order = TestResources.buildOrderWithItems(100, new BigDecimal("10.00"));
        UserEntity user = new UserEntity();

        List<OrderDiscountEntity> result = bulkDiscountStrategy.applyDiscount(order, user);

        assertThat(result).hasSize(1);
        OrderDiscountEntity discount = result.get(0);
        assertThat(discount.getType()).isEqualTo(DiscountType.BULK);
        assertThat(discount.getAmountSaved()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(discount.getDiscountPercentage()).isEqualByComparingTo(new BigDecimal("5"));
    }

    @Test
    void givenMultipleItemsSomeAboveThreshold_applyDiscount_shouldApplyOnlyToEligibleItems() {
        OrderEntity order = TestResources.buildOrderWithItems(10, new BigDecimal("10.00"));

        ProductEntity bulkProduct = ProductEntity.builder().price(new BigDecimal("10.00")).build();
        order.addItem(bulkProduct, 200);

        UserEntity user = new UserEntity();

        List<OrderDiscountEntity> result = bulkDiscountStrategy.applyDiscount(order, user);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmountSaved()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    static class TestResources {
        public static OrderEntity buildOrderWithItems(int quantity, BigDecimal price) {
            UserEntity user = new UserEntity();
            Address address = new Address("123 Test Ave");
            OrderEntity order = OrderEntity.create(user, address);

            ProductEntity product = ProductEntity.builder().price(price).build();
            order.addItem(product, quantity);

            return order;
        }
    }
}
