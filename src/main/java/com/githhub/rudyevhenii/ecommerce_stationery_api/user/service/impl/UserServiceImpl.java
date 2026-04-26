package com.githhub.rudyevhenii.ecommerce_stationery_api.user.service.impl;

import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateProfileRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponseDto updateProfile(UUID userId, UpdateProfileRequestDto updateData) {
        return null;
    }

    @Override
    public UserResponseDto findById(UUID id) {
        return null;
    }

    @Override
    public void changePassword(UUID userId, ChangePasswordRequestDto passwordData) {

    }

    @Override
    public void assignRole(UUID userId, RoleType roleType) {

    }

    @Override
    public UserEntity getEntityByEmail(String email) {
        return null;
    }
}
