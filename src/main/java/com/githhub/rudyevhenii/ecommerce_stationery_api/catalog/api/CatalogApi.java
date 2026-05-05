package com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogRequestDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.catalog.dto.CatalogResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Tag(name = "Catalog API", description = "API for managing product catalogs")
public interface CatalogApi {

    @Operation(summary = "Get all catalogs", description = "Retrieves all available catalogs")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Catalogs retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - user already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<List<CatalogResponseDto>> getAllCatalogs();

    @Operation(summary = "Get catalog by ID", description = "Retrieves a specific catalog by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Catalogs retrieved successfully by ID"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CatalogResponseDto> getCatalogById(@PathVariable UUID id);

    @Operation(summary = "Create new catalog", description = "Creates a new catalog")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created - Catalog created successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflict - Catalog already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CatalogResponseDto> createCatalog(@Valid @RequestBody CatalogRequestDto request);

    @Operation(summary = "Update catalog", description = "Updates an existing catalog")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Catalog updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Not Found - Catalog not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<CatalogResponseDto> updateCatalog(@PathVariable UUID id,
                                                     @Valid @RequestBody CatalogRequestDto request);

    @Operation(summary = "Delete catalog", description = "Deletes an existing catalog")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "No content - Deleted a catalog successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid input",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Not Found - Catalog not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deleteCatalog(@PathVariable UUID id);
}