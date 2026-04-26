package com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository;

import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {

    Optional<RoleEntity> findByName(RoleType roleType);
}
