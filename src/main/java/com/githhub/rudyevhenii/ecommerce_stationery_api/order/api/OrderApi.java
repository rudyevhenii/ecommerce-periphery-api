package com.githhub.rudyevhenii.ecommerce_stationery_api.order.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.dto.ErrorResponse;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@Tag(name = "Order API", description = "Order management for users")
public interface OrderApi {

    @Operation(summary = "Get order by ID", description = "Retrieves a specific order by its unique identifier")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid order ID format",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Order not found with the given ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<OrderResponseDto> getOrderById(@PathVariable UUID id);

    @Operation(summary = "Get current user's orders", description = "Retrieves all orders belonging to the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Orders successfully retrieved"),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<OrderResponseDto>> getOrdersByUserId(@Parameter(hidden = true) @AuthenticationPrincipal UserEntity user);

    @Operation(summary = "Create new order", description = "Creates a new order for the authenticated user with the provided order items")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order successfully created"),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid order data or insufficient stock",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "User or product not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Insufficient stock for product",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody CreateOrderDto dto,
                                                 @Parameter(hidden = true) @AuthenticationPrincipal UserEntity user);

    @Operation(summary = "Get all orders", description = "Retrieves all orders in the system (admin only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "All orders successfully retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<List<OrderResponseDto>> getAllOrders();

    @Operation(summary = "Update order status", description = "Updates the status of an existing order (admin only)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Order status successfully updated"),
            @ApiResponse(responseCode = "400", description = "Bad request - invalid id or delivery status",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Forbidden - Admin access required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Order not found with the given ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Invalid deliver status transition for order",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    ResponseEntity<Void> updateOrderStatus(@PathVariable UUID id,
                                           @Valid @RequestBody UpdateOrderStatusDto dto);
}
