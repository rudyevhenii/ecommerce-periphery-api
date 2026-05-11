package com.github.rudyevhenii.ecommerce_stationery_api.order;

import com.github.rudyevhenii.ecommerce_stationery_api.order.event.OrderCreatedEvent;
import com.github.rudyevhenii.ecommerce_stationery_api.product.ProductEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.domain.AbstractAggregateRoot;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = OrderEntity.TABLE_NAME)
public class OrderEntity extends AbstractAggregateRoot<OrderEntity> {
    public static final String TABLE_NAME = "orders";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "fullAddress", column = @Column(name = "shipping_address", nullable = false))
    })
    private Address shippingAddress;

    @Column(nullable = false)
    private Instant orderDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "subtotal_amount", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "subtotal_currency", nullable = false))
    })
    private Money subtotal;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_discount_amount", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "total_discount_currency", nullable = false))
    })
    private Money totalDiscount;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount", column = @Column(name = "total_amount_amount", nullable = false)),
            @AttributeOverride(name = "currency", column = @Column(name = "total_amount_currency", nullable = false))
    })
    private Money totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus deliveryStatus;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> orderItems = new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDiscountEntity> orderDiscounts = new ArrayList<>();

    public static OrderEntity create(UserEntity user, Address address) {
        OrderEntity order = new OrderEntity();
        order.user = user;
        order.shippingAddress = address;
        order.orderDate = Instant.now();
        order.deliveryStatus = DeliveryStatus.PENDING;

        order.subtotal = new Money(BigDecimal.ZERO, "USD");
        order.totalDiscount = new Money(BigDecimal.ZERO, "USD");
        order.totalAmount = new Money(BigDecimal.ZERO, "USD");

        return order;
    }

    public void addItem(ProductEntity product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Money priceAtPurchase = new Money(product.getPrice(), "USD");
        OrderItemEntity item = new OrderItemEntity(this, product, quantity, priceAtPurchase);
        this.orderItems.add(item);

        this.subtotal = this.subtotal.add(priceAtPurchase.multiply(quantity));
    }

    public void finalizeCreation() {
        registerEvent(new OrderCreatedEvent(this));
    }

    public void applyDiscounts(Money finalTotal, Money finalDiscount) {
        this.totalAmount = finalTotal;
        this.totalDiscount = finalDiscount;
    }

    public void addAppliedDiscount(OrderDiscountEntity discount) {
        this.orderDiscounts.add(discount);
        discount.setOrder(this);
    }

    public void changeDeliveryStatus(DeliveryStatus newStatus) {
        if (!this.deliveryStatus.canTransitionTo(newStatus)) {
            throw new IllegalStateException("Invalid transition: Order status cannot be changed from '%s' to '%s'."
                    .formatted(this.deliveryStatus, newStatus));
        }
        this.deliveryStatus = newStatus;
    }
}
