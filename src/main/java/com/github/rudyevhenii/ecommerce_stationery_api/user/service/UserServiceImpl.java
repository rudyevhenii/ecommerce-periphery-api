package com.github.rudyevhenii.ecommerce_stationery_api.user.service;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InvalidPasswordException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.NewPasswordSameAsOldException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.PasswordConfirmationException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.user.LoyaltyTier;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateUserRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.mapper.UserMapper;
import com.github.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDto viewProfile(UUID userId) {
        return userMapper.toDto(findUserById(userId));
    }

    @Override
    @Transactional
    public UserResponseDto updateProfile(UUID userId, UpdateUserRequestDto dto) {
        UserEntity user = findUserById(userId);
        userMapper.toUpdateEntity(dto, user);

        return userMapper.toDto(user);
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequestDto dto) {
        validateNewPasswordMatchesConfirm(dto);
        UserEntity user = findUserById(userId);

        validateCurrentPasswordCorrect(dto, user);
        validateNewPasswordNotEqualOld(dto, user);

        user.setPassword(passwordEncoder.encode(dto.newPassword()));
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

    private UserEntity findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist"));
    }

    private void validateNewPasswordMatchesConfirm(ChangePasswordRequestDto dto) {
        if (!dto.newPassword().equals(dto.confirmPassword())) {
            throw new PasswordConfirmationException("New password and confirmation do not match");
        }
    }

    private void validateCurrentPasswordCorrect(ChangePasswordRequestDto dto, UserEntity user) {
        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Current password provided is incorrect");
        }
    }

    private void validateNewPasswordNotEqualOld(ChangePasswordRequestDto dto, UserEntity user) {
        if (passwordEncoder.matches(dto.newPassword(), user.getPassword())) {
            throw new NewPasswordSameAsOldException("New password cannot be the same as the current one");
        }
    }
}
