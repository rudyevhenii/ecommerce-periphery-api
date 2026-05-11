package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.github.rudyevhenii.ecommerce_stationery_api.order.mapper.OrderMapper;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher publisher;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getOrdersByUserId(UUID userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDto getOrderById(UUID id) {
        OrderEntity order = findOrderById(id);
        return orderMapper.toDto(order);
    }

    @Override
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void updateOrderStatus(UUID id, UpdateOrderStatusDto dto) {
        OrderEntity order = findOrderById(id);
        DeliveryStatus oldStatus = order.getDeliveryStatus();
        DeliveryStatus newStatus = dto.getDeliveryStatus();

        order.changeDeliveryStatus(dto.getDeliveryStatus());

        if (dto.getDeliveryStatus().equals(DeliveryStatus.DELIVERED)) {
            publisher.publishEvent(new OrderDeliveredEvent(order.getUser().getId()));
        }
        log.info("Order [{}] status successfully changed: {} -> {}", id, oldStatus, newStatus);
    }

    private OrderEntity findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

}