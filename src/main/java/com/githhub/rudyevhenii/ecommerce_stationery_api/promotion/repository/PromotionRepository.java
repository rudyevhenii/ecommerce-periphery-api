package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.PromotionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PromotionRepository extends JpaRepository<PromotionEntity, UUID> {

    @Query("""
            SELECT p FROM PromotionEntity p
            WHERE p.isActive = true
            AND p.startDate <= :now
            AND p.endDate >= :now
            """)
    List<PromotionEntity> findActivePromotions(@Param("now") Instant now);

    boolean existsByName(String name);
}
