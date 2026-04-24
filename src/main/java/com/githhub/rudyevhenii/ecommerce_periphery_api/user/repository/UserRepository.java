package com.githhub.rudyevhenii.ecommerce_periphery_api.user.repository;

import com.githhub.rudyevhenii.ecommerce_periphery_api.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}
