package com.githhub.rudyevhenii.ecommerce_stationery_api.order.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

    List<OrderEntity> findByUserId(UUID userId);

}
