# Audit Report: Order Management and Pricing Engine

This report analyzes the interaction between the orchestration services and the pricing engine within the ecommerce-stationery-api project. It focuses on where business rules live, the testing implications, code smells, and suggestions for architectural evolution.


## 1) Business Logic Distribution

- Core orchestration and state changes
- Pricing and discounts orchestration
- Domain entities and their tiny behavioral responsibilities

Key components involved:
- OrderServiceImpl
- PricingServiceImpl
- DiscountStrategy implementations (BulkDiscountStrategy, LoyaltyDiscountStrategy, PromotionDiscountStrategy)
- Domain entities: OrderEntity, OrderItemEntity, OrderDiscountEntity, ProductEntity, UserEntity
- Supporting: OrderMapper, GeneratorUtils (not shown in excerpts but referenced in the project)

What rules live where:
- OrderServiceImpl (Orchestration & Workflow)
  - Orchestrates order creation: reserves stock, computes item subtotals, builds OrderEntity, and delegates discounts to PricingService.
  - Throws InsufficientStockException when stock is insufficient (reserveProductStock).
  - Uses Instant.now() to set orderDate during order creation (testable via clock/wrapper, see recommendations).
  - Publishes OrderDeliveredEvent when order status transitions to DELIVERED.

- PricingServiceImpl (Pricing engine)
  - Initializes order totals: totalAmount = subtotal, totalDiscount = zero.
  - Iterates over a list of DiscountStrategy implementations and aggregates returned OrderDiscountEntity items.
  - Updates the order’s totalDiscount and subtracts discount amounts from totalAmount as discounts cascade.
  - Adds each produced OrderDiscountEntity to the order via order.addAppliedDiscount(discount).
  - Clamps totalAmount to zero if discounts exceed subtotal (no negative totals).

- DiscountStrategy implementations (strategy pattern)
  - Each strategy encapsulates its own discount logic and returns a List<OrderDiscountEntity> for an order and user.
  - PricingServiceImpl composes these results and mutates the OrderEntity accordingly.

- Domain entities (OrderEntity, OrderDiscountEntity, OrderItemEntity)
  - OrderEntity acts as the aggregate root with a small set of mutators: addOrderItem and addAppliedDiscount.
  - OrderDiscountEntity represents a single discount after applying a strategy.
  - The rest of the business logic, such as calculating subtotal and resolving products, happens in OrderServiceImpl or dedicated helpers.

- Money handling and currency
  - The codebase uses BigDecimal for monetary values (subtotal, totalAmount, totalDiscount).
  - There is no dedicated Money value object visible in the provided excerpts (see Code Smells section for implications).

Evidence references (by class and method names):
- OrderServiceImpl.createOrder: builds order, reserves stock, computes subtotal, saves order, triggers pricing, emits events.
- PricingServiceImpl.calculateAndApplyDiscounts: initializes totals and processes discount strategies to mutate order amounts.
- OrderEntity.addOrderItem and OrderEntity.addAppliedDiscount: demonstrate minimal domain-level mutators on the aggregate.
- DiscountStrategy interface: contract for discount application and helper methods for currency math (calculateDiscount, toMultiplier).


## 2) Architectural pattern: Anemic vs Rich Domain Model

- Observations:
  - Business logic is primarily orchestrated in services (OrderServiceImpl, PricingServiceImpl) rather than inside domain entities, which is indicative of an Anemic Domain Model.
  - OrderEntity serves as a data container with a few mutation helpers (addOrderItem, addAppliedDiscount) but lacks rich behavior or invariants that enforce business rules by itself.
  - The presence of Instant.now() and direct mutation of monetary fields in services suggests opportunities to push domain logic closer to entities and/or introduce value objects.

- Examples from code:
  - OrderServiceImpl handles stock checks, subtotal calculation, item creation, and subsequent discount application via PricingService.
  - PricingServiceImpl mutates order state (totalAmount, totalDiscount) and appends discounts to the order using order.addAppliedDiscount().
  - OrderEntity exposes minimal behavioral methods (addOrderItem, addAppliedDiscount) but does not encapsulate complex invariants (e.g., never negative total amounts or aggregated validation rules).

- Conclusion:
  - The codebase leans toward an Anemic Domain Model with rich orchestration in services. There is room to evolve toward a Rich Domain Model by introducing value objects (money), encapsulating price/discount invariants inside the Order aggregate, and moving validation logic into domain boundaries (aggregate roots).


## 3) Testing Pain Points

- Unit testing challenges and areas that are hard to isolate:
  - High degree of coupling in tests due to multiple dependencies: for OrderServiceImpl tests, mocks for OrderRepository, ProductRepository, UserRepository, OrderMapper, PricingService, and ApplicationEventPublisher are required to exercise a single flow. This increases boilerplate and makes tests brittle to internal refactors.
  - Time-based logic: OrderServiceImpl uses Instant.now() to set orderDate. Tests need to mock or wrap time to get deterministic results. The provided tests do not mock time and rely on exact time equality only if asserted, so time becomes an illusion rather than a testable invariant.
  - Money and currency logic: The lot of BigDecimal arithmetic (subtotal, totalDiscount, totalAmount) can be error-prone. Tests must cover scenarios of cascading discounts and edge cases (discounts exceeding subtotal) which require carefully crafted mocks and objects.
  - Testing cascading discounts: PricingServiceImpl applies multiple strategies; testing requires mocking multiple DiscountStrategy implementations and verifying the final totals and the number of applied discounts. This can become brittle if strategy contracts evolve.

- State mutation and side effects:
  - PricingServiceImpl mutates the OrderEntity in place, which can complicate isolated unit tests if the OrderEntity becomes more feature-rich.
  - OrderServiceImpl mutates the Product stock when reserving stock, which ties to persistence state and makes pure unit tests more involved since you need to mock productRepository and inventory side-effects.

- External factors:
  - Event publishing (OrderDeliveredEvent) relies on a Spring ApplicationEventPublisher. In unit tests, this is mocked, but in integration tests you'd need a reliable consumer, or switch to a transactional outbox to avoid eventual consistency surprises.


## 4) Code Smells (Minimum 3)

- Money represented as BigDecimal without a Money value object (Primitive Obsession)
  - Subtotal, totalDiscount, and totalAmount are BigDecimal primitives used in business logic without a dedicated Money type or currency semantics. This can lead to precision and rounding errors and makes cross-cutting concerns like currency formatting harder to manage.

- Feature Envy and responsibilities spread across services
  - Order creation and stock reservation are handled in OrderServiceImpl, while the actual discount calculations are performed by PricingServiceImpl. The domain entity OrderEntity is relatively passive, containing only addOrderItem and addAppliedDiscount. The logic could be moved into the Order aggregate to enforce invariants and unify behavior.

- Long methods and high cognitive load
  - OrderServiceImpl#createOrder currently performs multiple steps: validate user, loop through items, reserve stock, compute subtotals, assemble OrderEntity, and trigger discounts; this could be decomposed into smaller private methods or domain services to improve readability and testability.

- Data Clumps and DTO-heavy interactions
  - Many data transfer objects (CreateOrderDto, CreateOrderItemDto) travel through layers and are used in multiple places. While DTOs are necessary for API boundaries, enabling a richer domain model could reduce DTO surface area and improve encapsulation.

- Time-based logic without abstraction
  - Instant.now() usage introduces non-determinism in tests and makes the code harder to test. Wrapping time access behind a Clock-like abstraction would allow deterministic unit tests.


## 5) Strategic Architectural Evolution (2–3 major shifts)

- Shift 1: Move to a Rich Domain Model with Money Value Objects
- Introduce a Money value object to encapsulate currency, amount, and arithmetic rules (addition, subtraction, rounding).
- Move pricing and validation logic into the Order aggregate where invariant rules can be enforced (e.g., totalAmount never negative, discount sum respects business constraints).
- This aligns with Domain-Driven Design (DDD) patterns and reduces the need for pervasive BigDecimal math in services.

- Shift 2: Domain Events and Transactional Outbox
- Replace direct ApplicationEventPublisher usage with a transactional outbox pattern for events (OrderCreated, OrderDiscountApplied, OrderDelivered).
- This decouples in-process state transitions from eventual event processing, enabling more deterministic tests and resilience to failures.

- Shift 3: Time Abstraction for Deterministic Testing
- Introduce a Clock abstraction (e.g., TimeProvider or DomainClock) that can be injected in tests to return deterministic Instant values.
- Facilitate deterministic unit tests for orderDate and time-based logic without sacrificing production behavior.

- Optional Shift 4: DTO Reduction or Anti-Corruption Layer
- Consider reducing DTO surface area by introducing domain services that map to a stable Domain API, or implement an anti-corruption layer between the API and the domain model to reduce cross-boundary coupling.

