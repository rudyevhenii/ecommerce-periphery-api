package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InvalidOrderStatusTransitionException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.github.rudyevhenii.ecommerce_stationery_api.order.mapper.OrderMapper;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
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

        validateOrderDeliveryStatus(order.getDeliveryStatus(), dto.getDeliveryStatus());
        order.changeDeliveryStatus(dto.getDeliveryStatus());

        if (dto.getDeliveryStatus().equals(DeliveryStatus.DELIVERED)) {
            publisher.publishEvent(new OrderDeliveredEvent(order.getUser().getId()));
        }
    }

    private ProductEntity findProductById(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: %s"
                        .formatted(productId)));
    }

    private void validateOrderDeliveryStatus(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new InvalidOrderStatusTransitionException(
                    "Invalid transition: Order status cannot be changed from '%s' to '%s'."
                            .formatted(currentStatus, newStatus));
        }
    }

    private OrderEntity findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

}