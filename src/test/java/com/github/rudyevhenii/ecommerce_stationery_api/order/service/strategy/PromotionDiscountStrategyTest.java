package com.github.rudyevhenii.ecommerce_stationery_api.order.service.strategy;

import com.github.rudyevhenii.ecommerce_stationery_api.catalog.CatalogEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import com.github.rudyevhenii.ecommerce_stationery_api.order.Address;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DiscountType;
import com.github.rudyevhenii.ecommerce_stationery_api.order.Money;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderDiscountEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.PromotionEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.PromotionType;
import com.github.rudyevhenii.ecommerce_stationery_api.promotion.repository.PromotionRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PromotionDiscountStrategyTest {

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private GeneratorUtils generator;

    @InjectMocks
    private PromotionDiscountStrategy promotionDiscountStrategy;

    @Test
    void givenNoActivePromotions_applyDiscount_shouldReturnEmptyList() {
        when(generator.now()).thenReturn(Instant.now());
        when(promotionRepository.findActivePromotions(any())).thenReturn(Collections.emptyList());

        OrderEntity order = OrderEntity.create(new UserEntity(), new Address("123"));
        List<OrderDiscountEntity> result = promotionDiscountStrategy.applyDiscount(order, new UserEntity());

        assertThat(result).isEmpty();
    }

    @Test
    void givenTimeBasedPromotion_applyDiscount_shouldCalculateFromTotalAmount() {
        PromotionEntity promo = TestResources.buildTimeBasedPromotion(new BigDecimal("10.00"));
        when(generator.now()).thenReturn(Instant.now());
        when(promotionRepository.findActivePromotions(any())).thenReturn(List.of(promo));

        OrderEntity order = OrderEntity.create(new UserEntity(), new Address("123 Test Ave"));
        ReflectionTestUtils.setField(order, "totalAmount", new Money(new BigDecimal("500.00"), "USD"));
        UserEntity user = new UserEntity();

        List<OrderDiscountEntity> result = promotionDiscountStrategy.applyDiscount(order, user);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmountSaved()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(result.get(0).getType()).isEqualTo(DiscountType.PROMO_ACTIONS);
    }

    @Test
    void givenCategoryBasedPromotion_applyDiscount_shouldCalculateOnlyForMatchingItems() {
        PromotionEntity promo = TestResources.buildCategoryBasedPromotion(new BigDecimal("20.00"), TestResources.CATALOG_ID);

        when(generator.now()).thenReturn(Instant.now());
        when(promotionRepository.findActivePromotions(any())).thenReturn(List.of(promo));

        OrderEntity order = OrderEntity.create(new UserEntity(), new Address("123 Test Ave"));

        ProductEntity matchingProduct = TestResources.buildProductWithCatalog(new BigDecimal("10.00"), TestResources.CATALOG_ID);
        order.addItem(matchingProduct, 10);

        ProductEntity nonMatchingProduct = TestResources.buildProductWithCatalog(new BigDecimal("100.00"), UUID.randomUUID());
        order.addItem(nonMatchingProduct, 5);

        UserEntity user = new UserEntity();

        List<OrderDiscountEntity> result = promotionDiscountStrategy.applyDiscount(order, user);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAmountSaved()).isEqualByComparingTo(new BigDecimal("20.00"));
    }

    static class TestResources {
        public static final UUID CATALOG_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

        public static PromotionEntity buildTimeBasedPromotion(BigDecimal percentage) {
            return PromotionEntity.builder()
                    .name("Weekend Sale")
                    .type(PromotionType.TIME_BASED)
                    .discountPercentage(percentage)
                    .build();
        }

        public static PromotionEntity buildCategoryBasedPromotion(BigDecimal percentage, UUID catalogId) {
            CatalogEntity catalog = new CatalogEntity();
            catalog.setId(catalogId);

            return PromotionEntity.builder()
                    .name("Category Sale")
                    .type(PromotionType.CATEGORY_BASED)
                    .discountPercentage(percentage)
                    .catalog(catalog)
                    .build();
        }

        public static ProductEntity buildProductWithCatalog(BigDecimal price, UUID catalogId) {
            CatalogEntity catalog = new CatalogEntity();
            catalog.setId(catalogId);

            return ProductEntity.builder()
                    .price(price)
                    .catalog(catalog)
                    .build();
        }
    }
}
