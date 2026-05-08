package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InsufficientStockException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.InvalidOrderStatusTransitionException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderItemDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.OrderResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.github.rudyevhenii.ecommerce_stationery_api.order.mapper.OrderMapper;
import com.github.rudyevhenii.ecommerce_stationery_api.order.mapper.OrderMapperImpl;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static com.github.rudyevhenii.ecommerce_stationery_api.order.service.OrderServiceImplTest.TestResources.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PricingService pricingService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Spy
    private OrderMapper orderMapper = new OrderMapperImpl();

    @InjectMocks
    private OrderServiceImpl orderService;

    @Captor
    private ArgumentCaptor<OrderEntity> orderCaptor;

    @Test
    void whenCreateOrder_givenValidData_thenOrderSavedAndPricingApplied() {
        UserEntity user = TestResources.buildUserEntity();
        ProductEntity product = TestResources.buildProductEntity(50); 
        CreateOrderDto requestDto = TestResources.buildCreateOrderDto(5); 

        when(userRepository.findById(TestResources.USER_ID)).thenReturn(Optional.of(user));
        when(productRepository.findById(TestResources.PRODUCT_ID)).thenReturn(Optional.of(product));

        when(orderRepository.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            OrderEntity savedOrder = invocation.getArgument(0);
            savedOrder.setId(TestResources.ORDER_ID); 
            return savedOrder;
        });

        OrderResponseDto response = orderService.createOrder(TestResources.USER_ID, requestDto);

        assertThat(product.getStockQuantity()).isEqualTo(45);

        verify(pricingService, times(1)).calculateAndApplyDiscounts(any(OrderEntity.class), eq(user));

        verify(orderRepository).save(orderCaptor.capture());
        OrderEntity capturedOrder = orderCaptor.getValue();

        assertThat(capturedOrder.getUser().getId()).isEqualTo(TestResources.USER_ID);
        assertThat(capturedOrder.getSubtotal()).isEqualByComparingTo(new BigDecimal("50.00")); 
        assertThat(capturedOrder.getOrderItems()).hasSize(1);

        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(TestResources.ORDER_ID);
    }

    @Test
    void whenCreateOrder_givenInsufficientStock_thenThrowExceptionAndAbort() {
        UserEntity user = TestResources.buildUserEntity();
        ProductEntity product = TestResources.buildProductEntity(2); 
        CreateOrderDto requestDto = TestResources.buildCreateOrderDto(5); 

        when(userRepository.findById(TestResources.USER_ID)).thenReturn(Optional.of(user));
        when(productRepository.findById(TestResources.PRODUCT_ID)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> orderService.createOrder(TestResources.USER_ID, requestDto)).isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Insufficient stock for product");

        verify(pricingService, never()).calculateAndApplyDiscounts(any(), any());
        verify(orderRepository, never()).save(any());

        assertThat(product.getStockQuantity()).isEqualTo(2);
    }

    @Test
    void whenCreateOrder_givenUserNotFound_thenThrowException() {
        CreateOrderDto requestDto = TestResources.buildCreateOrderDto(1);
        when(userRepository.findById(TestResources.USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(TestResources.USER_ID, requestDto)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User not found");

        verify(productRepository, never()).findById(any());
        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @MethodSource("provideValidOrderStatusTransitions")
    void givenValidStatusTransition_updateOrderStatus_shouldUpdateToValidOrderStatus(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        OrderEntity order = buildOrderEntity(currentStatus);
        UpdateOrderStatusDto dto = buildUpdateOrderStatusDto(newStatus);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        orderService.updateOrderStatus(ORDER_ID, dto);

        assertThat(order.getDeliveryStatus()).isEqualTo(newStatus);
        verify(eventPublisher, never()).publishEvent(any());
    }

    static Stream<Arguments> provideValidOrderStatusTransitions() {
        return Stream.of(Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.CONFIRMED), Arguments.of(DeliveryStatus.CONFIRMED, DeliveryStatus.SHIPPED));
    }

    @Test
    void givenValidStatusTransition_updateOrderStatus_shouldPublishOrderDeliveredEvent() {
        OrderEntity order = buildOrderEntity(DeliveryStatus.SHIPPED);
        UpdateOrderStatusDto dto = buildUpdateOrderStatusDto(DeliveryStatus.DELIVERED);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        orderService.updateOrderStatus(ORDER_ID, dto);

        assertThat(order.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
        verify(eventPublisher).publishEvent(buildOrderDeliveredEvent());
    }

    @ParameterizedTest
    @MethodSource("provideInvalidOrderStatusTransitions")
    void givenInvalidStatusTransition_updateOrderStatus_shouldThrowException(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        OrderEntity order = buildOrderEntity(currentStatus);
        UpdateOrderStatusDto dto = buildUpdateOrderStatusDto(newStatus);

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(ORDER_ID, dto)).isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessageContaining("Invalid transition: Order status cannot be changed");

        verify(eventPublisher, never()).publishEvent(any());
    }

    static Stream<Arguments> provideInvalidOrderStatusTransitions() {
        return Stream.of(Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.SHIPPED), Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.DELIVERED), Arguments.of(DeliveryStatus.CONFIRMED, DeliveryStatus.PENDING), Arguments.of(DeliveryStatus.CONFIRMED, DeliveryStatus.DELIVERED), Arguments.of(DeliveryStatus.SHIPPED, DeliveryStatus.PENDING), Arguments.of(DeliveryStatus.SHIPPED, DeliveryStatus.CONFIRMED));
    }

    static class TestResources {
        public static final UUID ORDER_ID = UUID.fromString("a1111111-1111-1111-1111-111111111111");
        public static final UUID USER_ID = UUID.fromString("b2222222-2222-2222-2222-222222222222");
        public static final UUID PRODUCT_ID = UUID.fromString("c3333333-3333-3333-3333-333333333333");

        public static UserEntity buildUserEntity() {
            return UserEntity.builder().id(USER_ID).firstName("John").lastName("Doe").build();
        }

        public static ProductEntity buildProductEntity(int stockQuantity) {
            return ProductEntity.builder()
                    .id(PRODUCT_ID)
                    .name("Test Product")
                    .price(new BigDecimal("10.00"))
                    .stockQuantity(stockQuantity)
                    .build();
        }

        public static CreateOrderDto buildCreateOrderDto(int requestedQuantity) {
            CreateOrderItemDto itemDto = new CreateOrderItemDto(PRODUCT_ID, requestedQuantity);
            return new CreateOrderDto("123 Test Ave", List.of(itemDto));
        }

        public static OrderEntity buildOrderEntity(DeliveryStatus initialStatus) {
            UserEntity user = new UserEntity();
            user.setId(USER_ID);

            return OrderEntity.builder().id(ORDER_ID).deliveryStatus(initialStatus).user(user).build();
        }

        public static UpdateOrderStatusDto buildUpdateOrderStatusDto(DeliveryStatus deliveryStatus) {
            return UpdateOrderStatusDto.builder().deliveryStatus(deliveryStatus).build();
        }

        public static OrderDeliveredEvent buildOrderDeliveredEvent() {
            return new OrderDeliveredEvent(USER_ID);
        }
    }
}

