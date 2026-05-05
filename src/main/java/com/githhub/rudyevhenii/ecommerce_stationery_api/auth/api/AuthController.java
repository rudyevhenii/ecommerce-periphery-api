package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.service.AuthService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;
import jakarta.validation.Valid;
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
public class AuthController implements AuthApi {

    private final AuthService authService;

    @Override
    @PostMapping("/register")
    public ResponseEntity<TokenResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        TokenResponseDto response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<TokenResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        TokenResponseDto response = authService.login(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }

    @Override
    @PostMapping("/refresh-token")
    public ResponseEntity<TokenResponseDto> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
        TokenResponseDto response = authService.refreshToken(request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(response);
    }
}
