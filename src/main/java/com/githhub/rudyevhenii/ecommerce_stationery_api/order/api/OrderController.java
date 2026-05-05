package com.githhub.rudyevhenii.ecommerce_stationery_api.order.api;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.service.OrderService;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController implements OrderApi {

    private final OrderService orderService;

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable UUID id) {
        OrderResponseDto response = orderService.getOrderById(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponseDto>> getOrdersByUserId(@AuthenticationPrincipal UserEntity user) {
        List<OrderResponseDto> response = orderService.getOrdersByUserId(user.getId());
        return ResponseEntity.ok(response);
    }

    @Override
    @PostMapping
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody CreateOrderDto dto,
                                                        @AuthenticationPrincipal UserEntity user) {
        OrderResponseDto response = orderService.createOrder(user.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    @GetMapping("/all")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {
        List<OrderResponseDto> response = orderService.getAllOrders();
        return ResponseEntity.ok(response);
    }

    @Override
    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable UUID id,
                                                  @Valid @RequestBody UpdateOrderStatusDto dto) {
        orderService.updateOrderStatus(id, dto);
        return ResponseEntity.noContent()
                .build();
    }
}