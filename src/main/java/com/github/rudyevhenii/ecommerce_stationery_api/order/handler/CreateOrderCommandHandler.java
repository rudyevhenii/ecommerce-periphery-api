package com.github.rudyevhenii.ecommerce_stationery_api.order.handler;

import com.github.rudyevhenii.ecommerce_stationery_api.exception.InsufficientStockException;
import com.github.rudyevhenii.ecommerce_stationery_api.exception.ResourceNotFoundException;
import com.github.rudyevhenii.ecommerce_stationery_api.order.Address;
import com.github.rudyevhenii.ecommerce_stationery_api.order.OrderEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.order.command.CreateOrderCommand;
import com.github.rudyevhenii.ecommerce_stationery_api.order.dto.CreateOrderItemDto;
import com.github.rudyevhenii.ecommerce_stationery_api.order.repository.OrderRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.order.service.PricingService;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.product.repository.ProductRepository;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreateOrderCommandHandler {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PricingService pricingService;

    @Transactional
    public OrderEntity handle(CreateOrderCommand command) {
        UserEntity user = findUserById(command.userId());
        Address address = new Address(command.shippingAddress());

        OrderEntity order = OrderEntity.create(user, address);

        for (CreateOrderItemDto itemDto : command.items()) {
            ProductEntity product = reserveProductStock(itemDto);
            order.addItem(product, itemDto.quantity());
        }
        pricingService.calculateAndApplyDiscounts(order, user);
        order.finalizeCreation();

        return orderRepository.save(order);
    }

    private ProductEntity reserveProductStock(CreateOrderItemDto orderItem) {
        ProductEntity product = findProductById(orderItem);

        if (product.getStockQuantity() < orderItem.quantity()) {
            throw new InsufficientStockException("Insufficient stock for product: %s"
                    .formatted(product.getName()));
        }

        product.setStockQuantity(product.getStockQuantity() - orderItem.quantity());
        return product;
    }

    private ProductEntity findProductById(CreateOrderItemDto orderItem) {
        return productRepository.findById(orderItem.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: %s"
                        .formatted(orderItem.productId())));
    }

    private UserEntity findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: %s"
                        .formatted(userId)));
    }
}
