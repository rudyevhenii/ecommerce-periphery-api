package com.githhub.rudyevhenii.ecommerce_stationery_api.user;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Getter
@RequiredArgsConstructor
public enum LoyaltyTier {
    STANDARD(BigDecimal.ZERO, BigDecimal.ZERO),
    BRONZE(new BigDecimal("5.00"), new BigDecimal("200")),
    SILVER(new BigDecimal("10.00"), new BigDecimal("500")),
    GOLD(new BigDecimal("15.00"), new BigDecimal("1000"));

    private final BigDecimal discountMultiplier;
    private final BigDecimal minTotalSpend;

    public static LoyaltyTier determineLoyaltyTier(BigDecimal totalSpend) {
        if (totalSpend.compareTo(GOLD.getMinTotalSpend()) >= 0) return GOLD;
        if (totalSpend.compareTo(SILVER.getMinTotalSpend()) >= 0) return SILVER;
        if (totalSpend.compareTo(BRONZE.getMinTotalSpend()) >= 0) return BRONZE;
        return STANDARD;
    }

}
