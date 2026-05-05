package com.githhub.rudyevhenii.ecommerce_stationery_api.order.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponseDto createOrder(UUID userId, CreateOrderDto dto);

    List<OrderResponseDto> getOrdersByUserId(UUID userId);

    OrderResponseDto getOrderById(UUID id);

    List<OrderResponseDto> getAllOrders();

    void updateOrderStatus(UUID id, UpdateOrderStatusDto dto);
}
