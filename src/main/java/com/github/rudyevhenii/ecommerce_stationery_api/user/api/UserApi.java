package com.github.rudyevhenii.ecommerce_stationery_api.user.api;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateUserRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;

@Tag(name = "User API", description = "API for managing user profile")
public interface UserApi {

    @Operation(summary = "View user profile", description = "Returns user profile details")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UserResponseDto> viewProfile(@Parameter(hidden = true) @AuthenticationPrincipal UserEntity user);

    @Operation(summary = "Update user profile", description = "Updates user profile with provided info")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<UserResponseDto> updateProfile(@Parameter(hidden = true) @AuthenticationPrincipal UserEntity user,
                                                  @Valid @RequestBody UpdateUserRequestDto dto);

    @Operation(summary = "Update user profile", description = "Updates user profile with provided info")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Password updated for user"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> changePassword(@Parameter(hidden = true) @AuthenticationPrincipal UserEntity user,
                                        @Valid @RequestBody ChangePasswordRequestDto dto);
}
