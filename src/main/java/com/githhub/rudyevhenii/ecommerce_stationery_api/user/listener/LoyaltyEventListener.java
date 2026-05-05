package com.githhub.rudyevhenii.ecommerce_stationery_api.user.listener;

import com.githhub.rudyevhenii.ecommerce_stationery_api.order.event.OrderDeliveredEvent;
import com.githhub.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.githhub.rudyevhenii.ecommerce_stationery_api.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class LoyaltyEventListener {

    private final UserService userService;
    private final OrderRepository orderRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderDeliveredEvent(OrderDeliveredEvent deliveredEvent) {
        BigDecimal totalSpend = orderRepository.calculateTotalSpendByUserId(deliveredEvent.userId());
        userService.updateLoyaltyTier(deliveredEvent.userId(), totalSpend);
    }

}
