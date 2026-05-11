package com.github.rudyevhenii.ecommerce_stationery_api.order.event;

import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;

public record OrderCreatedEvent(OrderEntity order) {
}
