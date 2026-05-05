package com.githhub.rudyevhenii.ecommerce_stationery_api.user.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateProfileRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;

import java.math.BigDecimal;
import java.util.UUID;

public interface UserService {

    UserResponseDto updateProfile(UUID userId, UpdateProfileRequestDto updateData);

    void changePassword(UUID userId, ChangePasswordRequestDto passwordData);

    UserResponseDto findById(UUID id);

    void assignRole(UUID userId, RoleType roleType);

    UserEntity getEntityByEmail(String email);

    void updateLoyaltyTier(UUID userId, BigDecimal totalSpend);
}
