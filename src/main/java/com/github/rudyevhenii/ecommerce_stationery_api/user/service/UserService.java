package com.github.rudyevhenii.ecommerce_stationery_api.user.service;

import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateUserRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;

import java.math.BigDecimal;
import java.util.UUID;

public interface UserService {

    UserResponseDto viewProfile(UUID userId);

    UserResponseDto updateProfile(UUID userId, UpdateUserRequestDto dto);

    void changePassword(UUID userId, ChangePasswordRequestDto dto);

    void updateLoyaltyTier(UUID userId, BigDecimal totalSpend);
}
