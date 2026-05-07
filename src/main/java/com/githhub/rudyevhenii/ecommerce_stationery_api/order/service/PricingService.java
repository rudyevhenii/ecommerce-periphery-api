package com.githhub.rudyevhenii.ecommerce_stationery_api.order.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;

public interface PricingService {

    void calculateAndApplyDiscounts(OrderEntity order, UserEntity user);
}
