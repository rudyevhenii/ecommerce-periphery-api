package com.githhub.rudyevhenii.ecommerce_stationery_api.auth.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.LoginRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RefreshTokenRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.auth.dto.TokenResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "Auth API", description = "Authentication and token management")
public interface AuthApi {

    @Operation(summary = "Register new user", description = "Creates a new user account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - User already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<TokenResponseDto> register(@RequestBody RegisterRequestDto request);

    @Operation(summary = "Login existing user", description = "Authenticates user and returns tokens")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login successful"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid email or password",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<TokenResponseDto> login(@RequestBody LoginRequestDto request);

    @Operation(summary = "Refresh access token", description = "Generates a new access token using refresh token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid refresh token",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Not found - User does not exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<TokenResponseDto> refreshToken(@RequestBody RefreshTokenRequestDto request);
}
