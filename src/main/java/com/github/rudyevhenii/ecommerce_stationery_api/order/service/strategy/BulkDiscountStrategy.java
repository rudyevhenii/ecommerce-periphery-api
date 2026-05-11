package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

@Component
@Order(1)
public class BulkDiscountStrategy implements DiscountStrategy {

    private static final int BULK_QUANTITY_THRESHOLD = 50;
    private static final BigDecimal PERCENTAGE_DISCOUNT = new BigDecimal("5");
    private static final String BULK_DISCOUNT_NAME = "Bulk Discount: %d+ pcs (-%s%%)"
            .formatted(BULK_QUANTITY_THRESHOLD, PERCENTAGE_DISCOUNT);

    @Override
    public List<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user) {
        BigDecimal totalBulkDiscount = BigDecimal.ZERO;

        for (OrderItemEntity item : order.getOrderItems()) {
            if (item.getQuantity() > BULK_QUANTITY_THRESHOLD) {
                BigDecimal itemSubtotal = item.getPriceAtPurchase()
                        .getAmount()
                        .multiply(BigDecimal.valueOf(item.getQuantity()));

                BigDecimal percentage = toMultiplier(PERCENTAGE_DISCOUNT);
                totalBulkDiscount = totalBulkDiscount.add(calculateDiscount(itemSubtotal, percentage));
            }
        }
        if (totalBulkDiscount.compareTo(BigDecimal.ZERO) > 0) {
            OrderDiscountEntity discountEntity = buildDiscountEntity(order, totalBulkDiscount);
            return List.of(discountEntity);
        }
        return Collections.emptyList();
    }

    private OrderDiscountEntity buildDiscountEntity(OrderEntity order, BigDecimal discountAmount) {
        return OrderDiscountEntity.builder()
                .discountName(BULK_DISCOUNT_NAME)
                .type(DiscountType.BULK)
                .discountPercentage(PERCENTAGE_DISCOUNT)
                .amountSaved(discountAmount)
                .order(order)
                .build();
    }
}
