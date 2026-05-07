package com.githhub.rudyevhenii.ecommerce_stationery_api.user.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateProfileRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updateLoyaltyTier(UUID userId, BigDecimal totalSpend) {
        UserEntity userEntity = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: %s"
                        .formatted(userId)));

        LoyaltyTier newTier = LoyaltyTier.determineLoyaltyTier(totalSpend);

        if (!userEntity.getLoyaltyTier().equals(newTier)) {
            userEntity.setLoyaltyTier(newTier);
            userRepository.save(userEntity);
        }
    }
}
