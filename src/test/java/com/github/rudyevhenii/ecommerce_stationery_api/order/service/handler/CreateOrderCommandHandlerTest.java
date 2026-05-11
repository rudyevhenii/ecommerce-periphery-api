package com.github.rudyevhenii.ecommerce_stationery_api.order.service.handler;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InsufficientStockException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.command.CreateOrderCommand;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderItemDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.handler.CreateOrderCommandHandler;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.order.service.PricingService;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CreateOrderCommandHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PricingService pricingService;

    @InjectMocks
    private CreateOrderCommandHandler commandHandler;

    @Captor
    private ArgumentCaptor<OrderEntity> orderCaptor;

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void whenHandle_givenValidCommand_thenOrderSavedAndPricingApplied() {
        UserEntity user = UserEntity.builder().id(USER_ID).build();
        ProductEntity product = ProductEntity.builder()
                .id(PRODUCT_ID)
                .name("Pen")
                .price(new BigDecimal("10.00"))
                .stockQuantity(50)
                .build();

        CreateOrderCommand command = CreateOrderCommand.builder()
                .userId(USER_ID)
                .shippingAddress("123 Test Ave")
                .items(List.of(new CreateOrderItemDto(PRODUCT_ID, 5)))
                .build();

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(i -> i.getArgument(0));

        commandHandler.handle(command);

        assertThat(product.getStockQuantity()).isEqualTo(45);

        verify(pricingService).calculateAndApplyDiscounts(any(OrderEntity.class), eq(user));

        verify(orderRepository).save(orderCaptor.capture());
        OrderEntity capturedOrder = orderCaptor.getValue();

        assertThat(capturedOrder.getUser().getId()).isEqualTo(USER_ID);
        assertThat(capturedOrder.getSubtotal().getAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
        assertThat(capturedOrder.getOrderItems()).hasSize(1);
    }

    @Test
    void whenHandle_givenInsufficientStock_thenThrowExceptionAndAbort() {
        UserEntity user = UserEntity.builder().id(USER_ID).build();
        ProductEntity product = ProductEntity.builder()
                .id(PRODUCT_ID)
                .name("Pen")
                .price(new BigDecimal("10.00"))
                .stockQuantity(2)
                .build();

        CreateOrderCommand command = CreateOrderCommand.builder()
                .userId(USER_ID)
                .shippingAddress("123 Test Ave")
                .items(List.of(new CreateOrderItemDto(PRODUCT_ID, 5)))
                .build();

        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(productRepository.findById(PRODUCT_ID)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> commandHandler.handle(command))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock for product");

        verify(pricingService, never()).calculateAndApplyDiscounts(any(), any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void whenHandle_givenUserNotFound_thenThrowException() {
        CreateOrderCommand command = CreateOrderCommand.builder()
                .userId(USER_ID)
                .shippingAddress("123 Test Ave")
                .build();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commandHandler.handle(command))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(productRepository, never()).findById(any());
    }
}
