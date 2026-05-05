package com.githhub.rudyevhenii.ecommerce_stationery_api.order.service;

import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.InsufficientStockException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.InvalidOrderStatusTransitionException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.OrderItemEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderItemDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.mapper.OrderMapper;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher publisher;

    @Override
    @Transactional
    public OrderResponseDto createOrder(UUID userId, CreateOrderDto dto) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: %s"
                        .formatted(userId)));

        List<OrderItemEntity> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CreateOrderItemDto itemDto : dto.items()) {
            ProductEntity product = productRepository.findById(itemDto.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: %s"
                            .formatted(itemDto.productId())));

            if (product.getStockQuantity() < itemDto.quantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - itemDto.quantity());

            BigDecimal subTotal = product.getPrice().multiply(BigDecimal.valueOf(itemDto.quantity()));
            totalAmount = totalAmount.add(subTotal);

            items.add(createOrderItem(itemDto, product));
        }
        OrderEntity order = createOrder(dto, totalAmount, user);
        items.forEach(order::addOrderItem);

        return orderMapper.toDto(orderRepository.save(order));
    }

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
        OrderEntity order = findById(id);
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
        OrderEntity order = findById(id);

        validateOrderDeliveryStatus(order.getDeliveryStatus(), dto.deliveryStatus());
        order.setDeliveryStatus(dto.deliveryStatus());

        if (dto.deliveryStatus().equals(DeliveryStatus.DELIVERED)) {
            publisher.publishEvent(new OrderDeliveredEvent(order.getUser().getId()));
        }
    }

    private void validateOrderDeliveryStatus(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        if (!currentStatus.canTransitionTo(newStatus)) {
            throw new InvalidOrderStatusTransitionException(
                    "Invalid transition: Order status cannot be changed from '%s' to '%s'."
                            .formatted(currentStatus, newStatus));
        }
    }

    private OrderEntity findById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private static OrderEntity createOrder(CreateOrderDto dto, BigDecimal totalAmount, UserEntity user) {
        return OrderEntity.builder()
                .shippingAddress(dto.shippingAddress())
                .totalAmount(totalAmount)
                .deliveryStatus(DeliveryStatus.PENDING)
                .orderDate(Instant.now())
                .user(user)
                .build();
    }

    private static OrderItemEntity createOrderItem(CreateOrderItemDto itemDto, ProductEntity product) {
        return OrderItemEntity.builder()
                .quantity(itemDto.quantity())
                .priceAtPurchase(product.getPrice())
                .product(product)
                .build();
    }
}