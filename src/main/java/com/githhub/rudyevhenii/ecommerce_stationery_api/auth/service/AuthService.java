package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;

public interface AuthService {

    TokenResponseDto register(RegisterRequestDto registerRequestDto);

    TokenResponseDto login(LoginRequestDto loginRequestDto);

    TokenResponseDto refreshToken(RefreshTokenRequestDto refreshTokenRequestDto);
}
