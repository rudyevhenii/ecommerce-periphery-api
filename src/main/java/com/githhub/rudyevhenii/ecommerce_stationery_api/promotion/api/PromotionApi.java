package com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.ChangePromotionStatusRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.CreatePromotionRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.PromotionResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.promotion.dto.UpdatePromotionRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Tag(name = "Promotion API", description = "API for managing promotions")
public interface PromotionApi {

    @Operation(summary = "Create new promotion", description = "Creates a new promotion with the provided data")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Promotion successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Catalog does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Promotion already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<PromotionResponseDto> createPromotion(@RequestBody CreatePromotionRequestDto dto);

    @Operation(summary = "Get promotion by ID", description = "Retrieves a specific promotion by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Promotion successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Promotion does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<PromotionResponseDto> getPromotionById(@PathVariable UUID id);

    @Operation(summary = "Get all promotions", description = "Retrieves all available promotions")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Promotions successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<PromotionResponseDto>> getAllPromotions();

    @Operation(summary = "Get active promotions", description = "Retrieves all active promotions")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Promotions successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<PromotionResponseDto>> getActivePromotions();

    @Operation(summary = "Update promotion", description = "Updates an existing promotion with new data")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Promotion successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Promotion does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<PromotionResponseDto> updatePromotion(@PathVariable UUID id,
                                                         @RequestBody UpdatePromotionRequestDto dto);

    @Operation(summary = "Update promotion status", description = "Updates an existing promotion with new status")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Promotion status successfully updated"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Promotion does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<Void> changePromotionStatus(@PathVariable UUID id, @RequestBody ChangePromotionStatusRequestDto dto);

    @Operation(summary = "Delete promotion", description = "Deletes an existing promotion")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Promotion successfully deleted"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Promotion does not exist",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<Void> deletePromotion(@PathVariable UUID id);
}
