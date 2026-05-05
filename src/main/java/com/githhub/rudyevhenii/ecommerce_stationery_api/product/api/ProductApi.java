package com.githhub.rudyevhenii.ecommerce_stationery_api.product.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.CreateProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.ProductDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.dto.UpdateProductDto;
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

@Tag(name = "Product API", description = "API for managing products")
public interface ProductApi {

    @Operation(summary = "Get product by ID", description = "Retrieves a specific product by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Product found"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid ID format",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<ProductDto> getProductById(@PathVariable UUID id);

    @Operation(summary = "Get all products", description = "Retrieves all available products")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Products retrieved successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<ProductDto>> getAllProducts();

    @Operation(summary = "Create new product", description = "Creates a new product with the provided data")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Created - Product successfully created"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid product data",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Catalog not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Product already exists",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<ProductDto> createProduct(@RequestBody CreateProductDto request);

    @Operation(summary = "Update product", description = "Updates an existing product with new data")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Product updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid data or ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<ProductDto> updateProduct(@PathVariable UUID id, @RequestBody UpdateProductDto request);

    @Operation(summary = "Delete product", description = "Deletes a product by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "No Content - Product deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<Void> deleteProduct(@PathVariable UUID id);

    @Operation(summary = "Get products by catalog ID", description = "Retrieves all products belonging to a specific catalog")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK - Products retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Bad Request - Invalid catalog ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<ProductDto>> getProductsByCatalogId(@PathVariable UUID catalogId);
}
