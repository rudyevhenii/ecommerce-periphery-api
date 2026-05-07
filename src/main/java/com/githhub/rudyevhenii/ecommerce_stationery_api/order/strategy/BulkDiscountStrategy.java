package com.githhub.rudyevhenii.ecommerce_stationery_api.order.strategy;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@Order(1)
public class BulkDiscountStrategy implements DiscountStrategy {

    private static final int BULK_QUANTITY_THRESHOLD = 50;
    private static final BigDecimal PERCENTAGE_DISCOUNT = new BigDecimal("0.05");
    private static final String BULK_DISCOUNT_NAME = "Bulk Discount: %d+ pcs (-%s%%)"
            .formatted(BULK_QUANTITY_THRESHOLD, PERCENTAGE_DISCOUNT);

    @Override
    public Optional<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user) {
        BigDecimal totalBulkDiscount = BigDecimal.ZERO;

        for (OrderItemEntity item : order.getOrderItems()) {
            if (item.getQuantity() > BULK_QUANTITY_THRESHOLD) {
                BigDecimal itemSubtotal = item.getPriceAtPurchase().multiply(BigDecimal.valueOf(item.getQuantity()));

                BigDecimal itemDiscount = itemSubtotal.multiply(PERCENTAGE_DISCOUNT);
                totalBulkDiscount = totalBulkDiscount.add(itemDiscount);
            }
        }
        OrderDiscountEntity discountEntity = buildDiscountEntity(order, totalBulkDiscount);

        return Optional.of(discountEntity);
    }

    private OrderDiscountEntity buildDiscountEntity(OrderEntity order, BigDecimal discountAmount) {
        return OrderDiscountEntity.builder()
                .discountName(BULK_DISCOUNT_NAME)
                .type(DiscountType.BULK)
                .discountPercentage(PERCENTAGE_DISCOUNT.multiply(PERCENTAGE_MULTIPLIER))
                .amountSaved(discountAmount)
                .order(order)
                .build();
    }
}
