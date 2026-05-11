package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.PromotionEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.PromotionType;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.repository.PromotionRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Order(2)
public class PromotionDiscountStrategy implements DiscountStrategy {

    private final PromotionRepository promotionRepository;
    private final GeneratorUtils generator;

    @Override
    public List<OrderDiscountEntity> applyDiscount(OrderEntity order, UserEntity user) {
        List<PromotionEntity> activePromotions = promotionRepository.findActivePromotions(generator.now());
        List<OrderDiscountEntity> orderDiscounts = new ArrayList<>();

        for (PromotionEntity promotion : activePromotions) {
            BigDecimal amountSaved = BigDecimal.ZERO;
            BigDecimal percentage = toMultiplier(promotion.getDiscountPercentage());

            if (promotion.getType().equals(PromotionType.CATEGORY_BASED)) {
                for (OrderItemEntity item : order.getOrderItems()) {
                    if (item.getProduct().getCatalog() != null &&
                            item.getProduct().getCatalog().getId().equals(promotion.getCatalog().getId())) {
                        BigDecimal itemSubtotal = item.getPriceAtPurchase().getAmount()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));

                        amountSaved = amountSaved.add(calculateDiscount(itemSubtotal, percentage));
                    }
                }
            } else if (promotion.getType().equals(PromotionType.TIME_BASED)) {
                BigDecimal currentAmount = order.getTotalAmount().getAmount();
                amountSaved = amountSaved.add(calculateDiscount(currentAmount, percentage));
            }
            if (amountSaved.compareTo(BigDecimal.ZERO) > 0) {
                orderDiscounts.add(buildOrderDiscountEntity(promotion, order, amountSaved,
                        promotion.getDiscountPercentage()));
            }
        }
        return orderDiscounts;
    }

    private OrderDiscountEntity buildOrderDiscountEntity(PromotionEntity promotion, OrderEntity order,
                                                         BigDecimal amountSaved, BigDecimal discountPercentage) {
        return OrderDiscountEntity.builder()
                .discountName(promotion.getName())
                .type(DiscountType.PROMO_ACTIONS)
                .discountPercentage(discountPercentage)
                .amountSaved(amountSaved)
                .order(order)
                .build();
    }
}
