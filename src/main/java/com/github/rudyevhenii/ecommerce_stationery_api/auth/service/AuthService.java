package com.github.rudyevhenii.ecommerce_stationery_api.auth.service;

import com.github.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;

public interface AuthService {

    TokenResponseDto register(RegisterRequestDto registerRequestDto);

    TokenResponseDto login(LoginRequestDto loginRequestDto);

    TokenResponseDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto);
}
