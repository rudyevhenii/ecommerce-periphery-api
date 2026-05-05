package com.githhub.rudyevhenii.ecommerce_stationery_api.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum LoyaltyTier {
    STANDARD(BigDecimal.ZERO, BigDecimal.ZERO),
    BRONZE(new BigDecimal("0.05"), new BigDecimal("200")),
    SILVER(new BigDecimal("0.10"), new BigDecimal("500")),
    GOLD(new BigDecimal("0.15"), new BigDecimal("1000"));

    private final BigDecimal discountMultiplier;
    private final BigDecimal minTotalSpend;

    public BigDecimal calculateDiscount(BigDecimal originalPrice) {
        BigDecimal discount = originalPrice.multiply(getDiscountMultiplier());
        return originalPrice.subtract(discount);
    }

    public static LoyaltyTier determineLoyaltyTier(BigDecimal totalSpend) {
        if (totalSpend.compareTo(GOLD.getMinTotalSpend()) >= 0) return GOLD;
        if (totalSpend.compareTo(SILVER.getMinTotalSpend()) >= 0) return SILVER;
        if (totalSpend.compareTo(BRONZE.getMinTotalSpend()) >= 0) return BRONZE;
        return STANDARD;
    }

}
