package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.controller;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<TokenResponseDto> register(@RequestBody RegisterRequestDto request) {
        TokenResponseDto response = authService.register(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDto> login(@RequestBody LoginRequestDto request) {
        TokenResponseDto response = authService.login(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponseDto> refreshToken(@RequestBody RefreshTokenRequestDto request) {
        TokenResponseDto response = authService.refreshToken(request);

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
