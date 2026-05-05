package com.githhub.rudyevhenii.ecommerce_stationery_api.order.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

    List<OrderEntity> findByUserId(UUID userId);

    @Query("""
            SELECT COALESCE(SUM(o.totalAmount), 0)
            FROM OrderEntity o
            WHERE o.user.id = :userId
            AND o.deliveryStatus = 'DELIVERED'
            """)
    BigDecimal calculateTotalSpendByUserId(@Param("userId") UUID userId);
}
