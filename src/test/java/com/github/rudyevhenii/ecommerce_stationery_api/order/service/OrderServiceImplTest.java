package com.github.rudyevhenii.ecommerce_stationery_api.order.service;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InvalidOrderStatusTransitionException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.Address;
import com.github.rudyevhenii.ecommerce_stationery_api.order.DeliveryStatus;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.UpdateOrderStatusDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static com.github.rudyevhenii.ecommerce_stationery_api.order.service.OrderServiceImplTest.TestResources.ORDER_ID;
import static com.github.rudyevhenii.ecommerce_stationery_api.order.service.OrderServiceImplTest.TestResources.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OrderServiceImpl orderService;

    @ParameterizedTest
    @MethodSource("provideValidOrderStatusTransitions")
    void givenValidStatusTransition_updateOrderStatus_shouldUpdateToValidOrderStatus(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        OrderEntity order = buildOrderEntity(currentStatus);
        UpdateOrderStatusDto dto = UpdateOrderStatusDto.builder().deliveryStatus(newStatus).build();

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        orderService.updateOrderStatus(ORDER_ID, dto);

        assertThat(order.getDeliveryStatus()).isEqualTo(newStatus);
        verify(eventPublisher, never()).publishEvent(any());
    }

    static Stream<Arguments> provideValidOrderStatusTransitions() {
        return Stream.of(
                Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.CONFIRMED),
                Arguments.of(DeliveryStatus.CONFIRMED, DeliveryStatus.SHIPPED)
        );
    }

    @Test
    void givenValidStatusTransition_updateOrderStatus_shouldPublishOrderDeliveredEvent() {
        OrderEntity order = buildOrderEntity(DeliveryStatus.SHIPPED);
        UpdateOrderStatusDto dto = UpdateOrderStatusDto.builder().deliveryStatus(DeliveryStatus.DELIVERED).build();

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        orderService.updateOrderStatus(ORDER_ID, dto);

        assertThat(order.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
        verify(eventPublisher).publishEvent(new OrderDeliveredEvent(USER_ID));
    }

    @ParameterizedTest
    @MethodSource("provideInvalidOrderStatusTransitions")
    void givenInvalidStatusTransition_updateOrderStatus_shouldThrowException(DeliveryStatus currentStatus, DeliveryStatus newStatus) {
        OrderEntity order = buildOrderEntity(currentStatus);
        UpdateOrderStatusDto dto = UpdateOrderStatusDto.builder().deliveryStatus(newStatus).build();

        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(ORDER_ID, dto))
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessageContaining("Invalid transition");

        verify(eventPublisher, never()).publishEvent(any());
    }

    static Stream<Arguments> provideInvalidOrderStatusTransitions() {
        return Stream.of(
                Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.SHIPPED),
                Arguments.of(DeliveryStatus.PENDING, DeliveryStatus.DELIVERED),
                Arguments.of(DeliveryStatus.CONFIRMED, DeliveryStatus.PENDING),
                Arguments.of(DeliveryStatus.SHIPPED, DeliveryStatus.PENDING)
        );
    }

    private OrderEntity buildOrderEntity(DeliveryStatus initialStatus) {
        UserEntity user = UserEntity.builder().id(USER_ID).build();
        Address address = new Address("123 Test Ave");

        OrderEntity order = OrderEntity.create(user, address);

        ReflectionTestUtils.setField(order, "id", ORDER_ID);
        ReflectionTestUtils.setField(order, "deliveryStatus", initialStatus);

        return order;
    }

    static class TestResources {
        public static final UUID ORDER_ID = UUID.fromString("a1111111-1111-1111-1111-111111111111");
        public static final UUID USER_ID = UUID.fromString("b2222222-2222-2222-2222-222222222222");
    }
}

