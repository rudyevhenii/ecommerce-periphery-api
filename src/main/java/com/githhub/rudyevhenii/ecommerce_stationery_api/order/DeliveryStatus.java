package com.githhub.rudyevhenii.ecommerce_stationery_api.order;

import java.util.EnumSet;
import java.util.Set;

public enum DeliveryStatus {
    PENDING,
    CONFIRMED,
    SHIPPED,
    DELIVERED;

    private Set<DeliveryStatus> validTransitions;

    static {
        PENDING.validTransitions = EnumSet.of(CONFIRMED);
        CONFIRMED.validTransitions = EnumSet.of(SHIPPED);
        SHIPPED.validTransitions = EnumSet.of(DELIVERED);
        DELIVERED.validTransitions = EnumSet.noneOf(DeliveryStatus.class);
    }

    public boolean canTransitionTo(DeliveryStatus deliveryStatus) {
        return this.validTransitions.contains(deliveryStatus);
    }
}
