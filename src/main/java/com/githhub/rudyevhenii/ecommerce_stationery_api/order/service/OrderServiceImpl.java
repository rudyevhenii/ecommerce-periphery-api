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
    private final PricingService pricingService;
    private final ApplicationEventPublisher publisher;

    @Override
    @Transactional
    public OrderResponseDto createOrder(UUID userId, CreateOrderDto dto) {
        UserEntity user = findUserById(userId);
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItemEntity> items = new ArrayList<>();

        for (CreateOrderItemDto orderItem : dto.items()) {
            ProductEntity product = reserveProductStock(orderItem);

            BigDecimal subtotalOrderItem = calculateOrderTotalAmount(orderItem, product.getPrice());
            subtotal = subtotal.add(subtotalOrderItem);

            items.add(createOrderItem(orderItem, product));
        }
        OrderEntity order = createOrder(dto, subtotal, user);
        items.forEach(order::addOrderItem);

        pricingService.calculateAndApplyDiscounts(order, user);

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

        validateOrderDeliveryStatus(order.getDeliveryStatus(), dto.deliveryStatus());
        order.setDeliveryStatus(dto.deliveryStatus());

        if (dto.deliveryStatus().equals(DeliveryStatus.DELIVERED)) {
            publisher.publishEvent(new OrderDeliveredEvent(order.getUser().getId()));
        }
    }

    private BigDecimal calculateOrderTotalAmount(CreateOrderItemDto orderItem, BigDecimal productPrice) {
        return productPrice.multiply(BigDecimal.valueOf(orderItem.quantity()));
    }

    private ProductEntity reserveProductStock(CreateOrderItemDto orderItem) {
        ProductEntity product = findProductById(orderItem.productId());

        if (product.getStockQuantity() < orderItem.quantity()) {
            throw new InsufficientStockException("Insufficient stock for product: %s"
                    .formatted(product.getName()));
        }
        product.setStockQuantity(product.getStockQuantity() - orderItem.quantity());
        return product;
    }

    private ProductEntity findProductById(UUID productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: %s"
                        .formatted(productId)));
    }

    private UserEntity findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: %s"
                        .formatted(userId)));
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

    private OrderEntity createOrder(CreateOrderDto dto, BigDecimal subtotal, UserEntity user) {
        return OrderEntity.builder()
                .shippingAddress(dto.shippingAddress())
                .subtotal(subtotal)
                .orderDate(Instant.now())
                .user(user)
                .build();
    }

    private OrderItemEntity createOrderItem(CreateOrderItemDto itemDto, ProductEntity product) {
        return OrderItemEntity.builder()
                .quantity(itemDto.quantity())
                .priceAtPurchase(product.getPrice())
                .product(product)
                .build();
    }
}