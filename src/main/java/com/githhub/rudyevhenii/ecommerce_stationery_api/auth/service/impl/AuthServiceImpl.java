package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.impl;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.AuthService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.JwtService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.common.GeneratorUtils;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.JwtTokenExpirationException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceAlreadyExistsException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.mapper.UserMapper;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.RoleRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper mapper;
    private final GeneratorUtils generator;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;

    @Override
    public TokenResponseDto register(RegisterRequestDto request) {
        validateUserExists(request.getEmail());
        RoleEntity roleEntity = roleRepository.findByName(RoleType.USER)
                .orElseThrow(() -> new IllegalStateException("Role USER not found in database"));

        UserEntity savedEntity = userRepository.save(toEntity(request, roleEntity));

        return generateTokens(savedEntity);
    }

    @Override
    public TokenResponseDto login(LoginRequestDto request) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.getEmail(), request.getPassword()));

        UserDetails userDetails = (UserDetails) auth.getPrincipal();

        return generateTokens(userDetails);
    }

    @Override
    public TokenResponseDto refreshToken(RefreshTokenRequestDto refreshToken) {
        String email = jwtService.extractEmail(refreshToken.getRefreshToken());
        UserEntity userEntity = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User does not exist with email: %s".formatted(email)));

        if (!jwtService.isTokenValid(refreshToken.getRefreshToken(), userEntity)) {
            throw new JwtTokenExpirationException("Token is invalid for this user");
        }
        return generateTokens(userEntity);
    }

    private UserEntity toEntity(RegisterRequestDto request, RoleEntity roleEntity) {
        return UserEntity.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .createdAt(generator.now())
                .roles(List.of(roleEntity))
                .build();
    }

    private TokenResponseDto generateTokens(UserDetails userDetails) {
        return TokenResponseDto.builder()
                .accessToken(jwtService.generateAccessToken(userDetails))
                .refreshToken(jwtService.generateRefreshToken(userDetails))
                .build();
    }

    private void validateUserExists(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException("User already exists with email: %s".formatted(email));
        }
    }
}
