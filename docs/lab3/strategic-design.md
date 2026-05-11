# Strategic Domain Design for the E-commerce Stationery API

## 1. Business Rhythm & Existing Observations
The [`docs/REPORT.md`](docs/REPORT.md:6-118) already traces the orchestration direction: [`OrderServiceImpl.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/order/service/OrderServiceImpl.java:44-136) marshals user commands, stock gating, subtotal accumulation, and delivery state enforcement while [`PricingServiceImpl.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/order/service/PricingServiceImpl.java:18-35) orchestrates cascading discounts through the [`DiscountStrategy.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/order/service/strategy/DiscountStrategy.java:1) implementations. Passive aggregates such as [`OrderEntity.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/order/OrderEntity.java:45-93) and [`ProductEntity.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/product/ProductEntity.java:39-61) currently act as data carriers; our strategic retelling steers the design toward business-centric aggregates, clear bounded contexts, and a ubiquitous language that captures invariants.

## 2. Domain Event Modeling (Simplified Event Storming)

Instead of viewing the system as API endpoints and database transactions, we model it as a sequence of business intentions (Commands) and historical facts (Domain Events).

### 2.1 Commands
- **Submit Order** ― Issued when a customer finalizes their cart, triggering the order fulfillment workflow.
- **Validate Inventory** ― The command that subtracts quantities from the catalog buffer and raises a stock-out alert when requested quantities exceed physical availability.
- **Apply Discounts** ― The pricing engine executes through each discount strategy (bulk, promo, loyalty) to calculate the savings cascade and mutate the final totals on the order.
- **Confirm Delivery** ― Validates strict logistical transitions (e.g., ensuring an order is shipped before being delivered) before mutating the delivery progression state.
- **Notify Loyalty Program** ― The command that publishes a reward notification once the delivery reaches its final completed state.

### 2.2 Domain Events
- **Order Submitted** ― The aggregate successfully recorded the requested items and the subtotal baseline.
- **Stock Reserved** ― Each successful inventory check indicates that stock moved from the available pool to the reservation lock.
- **Stock Reservation Failed** ― The path raising a stock-out alert denotes that the requested order item could not be secured, halting the process.
- **Discounts Applied** ― Once the pricing engine finished, the order aggregate carried the applied savings, an adjusted total discount, and a safely clamped final total amount.
- **Order Delivered** ― The logistical transition to the final delivery state published a successful delivery notification.

### 2.3 Aggregates and Consistency Boundaries
- **Order Fulfillment Aggregate** ― Owns the line items, applied discounts, and the invariants around the subtotal baseline and final totals.
- **Inventory Buffer Aggregate** ― Holds the price, available stock quantity, and catalog membership to safely manage reservation locks without double-booking.
- **Pricing Engine Sub-aggregate** ― The combination of the pricing workflow and its specific incentive strategies forms the savings cascade that safeguards order totals from dropping below zero.

### 2.4 Business Scenarios (Mermaid Visualizations)

#### Scenario A: Order Submission and Stock Reservation
```mermaid
sequenceDiagram
    participant Customer
    participant OrderingWorkflow
    participant InventoryPolicy
    participant OrderAggregate
    participant PricingEngine

    Customer->>OrderingWorkflow: Submit Order command
    OrderingWorkflow->>InventoryPolicy: Validate & reserve stock loop
    InventoryPolicy-->>OrderingWorkflow: Stock decremented successfully
    OrderingWorkflow->>OrderAggregate: Record item & subtotal baseline
    OrderingWorkflow->>PricingEngine: Calculate and apply discounts
    PricingEngine->>OrderAggregate: Add savings & adjust final totals
    OrderingWorkflow-->>Customer: Order placed successfully
```

#### Scenario B: Discount Cascade
```mermaid
sequenceDiagram
    participant OrderAggregate
    participant PricingEngine
    participant BulkStrategy
    participant LoyaltyStrategy
    participant PromotionStrategy

    OrderAggregate->>PricingEngine: Trigger savings cascade
    PricingEngine->>BulkStrategy: Evaluate bulk thresholds
    BulkStrategy-->>PricingEngine: Bulk discount registered
    PricingEngine->>OrderAggregate: Record bulk savings
    PricingEngine->>LoyaltyStrategy: Evaluate tier incentive
    LoyaltyStrategy-->>PricingEngine: Loyalty discount registered
    PricingEngine->>OrderAggregate: Update intermediate totals
    PricingEngine->>PromotionStrategy: Evaluate active campaigns
    PromotionStrategy-->>PricingEngine: Promotion discount registered
    PricingEngine->>OrderAggregate: Clamp final amount to Zero Floor Guard
```

#### Scenario C: Delivery Confirmation and Loyalty Notification
```mermaid
sequenceDiagram
    participant LogisticsManager
    participant DeliveryProgression
    participant LoyaltyProgram

    LogisticsManager->>DeliveryProgression: Command: Confirm Delivery
    DeliveryProgression->>DeliveryProgression: Rule: Validate Strict Transition (SHIPPED -> DELIVERED)
    DeliveryProgression-->>LogisticsManager: Event: Delivery Status Transitioned
    DeliveryProgression->>LoyaltyProgram: Event: Order Delivered (Trigger Reward)
    LoyaltyProgram->>LoyaltyProgram: Action: Credit Loyalty Tier Incentive
```

## 3. Bounded Context Identification (3–5 Contexts)

| Context | Responsibility Statement | Advantage over the God Service |
| --- | --- | --- |
| **Ordering** | Owns the lifecycle of an order commitment, mediating item capture, subtotal calculation, and delivery status transitions while preserving the `Order Fulfillment Path`. | Isolates the workflow and aggregate invariants so the previously monolithic `OrderServiceImpl` can be replaced with a focused domain boundary.
| **Inventory** | Governs product availability, stock buffers, and the guarantees provided by `reserveProductStock()` for every `Product` SKU. | Keeps stock concerns away from ordering calculations, breaking the tight coupling between stock manipulation and subtotal logic that gave rise to a god service.
| **Pricing & Promotions** | Executes the layered incentive stack (bulk, loyalty, promotion) while enforcing the `Zero Floor Guard` that prevents negative totals. | Prevents feature envy by containing discount waterfalls in one bounded context instead of scattering them across multiple services.
| **Identity & Loyalty** | Captures the loyalty tier semantics, validates who can confirm deliveries, and produces `OrderDeliveredEvent` rewards. | Safeguards security and incentive vocabulary from contaminating the ordering workflow.
| **Catalog & Marketing** | Shapes how a product is presented (feature story, price tag, campaign segment) without surfacing stock or discount internals. | Separates customer-facing descriptions from inventory/pricing realities, delivering better modularity than the current god service.

## 4. Ubiquitous Language (Contextual Glossary)

### Ordering Context
- **Order** – a customer commitment capturing shipping address, items, subtotal, total discount, total amount, and delivery status inside the `Order` aggregate.
- **Order Item** – a requested stationery SKU and quantity that forms a line in the `Order Fulfillment Path`.
- **Delivery Status** – the progression marker (Pending → Confirmed → Shipped → Delivered) that gates event emission.
- **Completion Buffer** – the assurance that `totalAmount` never falls below zero, enforced by the `Zero Floor Guard` policy in `PricingServiceImpl`.
- **Order Fulfillment Path** – the workflow from submission through delivery confirmation inclusive of inventory and discount checks.

### Inventory Context
- **Product** – a stocked SKU with price, stock quantity, and catalog membership that maintains the `Stock Buffer` before shipping.
- **Stock Buffer** – the cushion between available and reserved stock engineered by `reserveProductStock()`.
- **Reserve Quantity** – the quantity claimed for a pending `Order` until it ships.
- **Restock Alert** – the signal that triggers replenishment when stock drops near the buffer.
- **Availability Claim** – the promise that a requested quantity has been reserved and will not be double-booked.

### Pricing & Promotions Context
- **Order** – the entirety of an order’s totals once discounts are applied, including `totalDiscount` and the clamped `totalAmount`.
- **Bulk Pricing Strategy** – the policy that reduces prices when quantities cross thresholds.
- **Loyalty Tier Incentive** – the reward unlocked by a customer’s loyalty tier and realized via the loyalty discount strategy.
- **Promotion Discount** – campaign-specific markdowns layered after bulk and loyalty incentives.
- **Savings Cascade** – the ordered application of strategies that update both `totalDiscount` and `totalAmount`.
- **Zero Floor Guard** – the guarantee that the aggregate never carries a negative total, mandated by the pricing boundary.

### Identity & Loyalty Context
- **User Tier** – the loyalty segment that determines permissible incentives when a delivered order triggers rewards.
- **Loyalty Tier Incentive** – credits awarded once a delivered order emits `OrderDeliveredEvent`.
- **Trust Envelope** – the security context ensuring only authorized users can progress delivery status.
- **Reward Event** – the `OrderDeliveredEvent` sent through `ApplicationEventPublisher` to the loyalty listener.
- **Delivery Confirmation** – the moment the order enters `DELIVERED` and loyalty stores credits.

### Catalog & Marketing Context
- **Product** – a marketing expression of stationery that highlights descriptions, recommended price tags, and campaign segments, distinct from stock status.
- **Price Tag** – the advertised figure that anchors promotional calculations.
- **Feature Story** – the narrative used in marketing to position each SKU.
- **Campaign Segment** – the customer grouping targeted by specific promotions.
- **List Price Reference** – the baseline price from which discounts cascade.

## 5. Strategic Comparison: Fixing the Anemic Model & Primitive Obsession
- The current orchestration documented in [`docs/REPORT.md`](docs/REPORT.md:6-118) shows a clear Anemic Domain Model: `OrderServiceImpl` and `PricingServiceImpl` own the orchestration while [`OrderEntity`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/order/OrderEntity.java:45-93) merely exposes mutators. The new bounded contexts and glossary relocate responsibilities such as subtotal enforcement, delivery transitions, and discount cascades into domain-specific boundaries, ensuring the `Order` aggregate embodies its rules rather than being a data bag.
- `BigDecimal` primitives for subtotal, `totalDiscount`, and `totalAmount` contributed to Primitive Obsession (see the audit’s code smell list). By renaming these computations as `Savings Cascade`, `Zero Floor Guard`, and `Stock Buffer`, we highlight the business intent behind arithmetic operations. This clarifies why introducing a Money value object or domain-specific scalar (e.g., `MonetaryAmount`) becomes a natural evolution within the ordering context.
