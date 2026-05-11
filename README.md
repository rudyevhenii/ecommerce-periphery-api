# E-commerce Stationery API

![Java 21](https://img.shields.io/badge/Java-21-blue?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square)
![Hibernate](https://img.shields.io/badge/Hibernate-JPA-purple?style=flat-square)

<details>
  <summary><b>📖 Project Overview</b></summary>
  <p>A high-quality, production-ready Spring Boot backend for an e‑commerce stationery platform. It features advanced order management, dynamic pricing strategies, and robust inventory control.</p>
</details>

## 🚀 Project Description
The **E-commerce Stationery API** is a modular enterprise-grade backend designed to manage the entire lifecycle of an online stationery store. Built with Java 21 and Spring Boot, the system emphasizes a clear separation of business logic, strong type safety, and a secure stateless architecture. It handles complex operations such as inventory reservation, promotional campaigns, and strict order fulfillment workflows.

## 🎯 Key Business Features
- **Advanced Pricing Engine:** Implements a cascading discount strategy (Bulk → Promotional → Loyalty Tier) ensuring accurate calculations, backed by a **Zero Floor Guard** to strictly prevent negative order totals.
- **Order Lifecycle Management:** Utilizes a strict state machine for delivery progressions (`PENDING` → `CONFIRMED` → `SHIPPED` → `DELIVERED`) to prevent invalid logistical transitions.
- **Robust Inventory Control:** Features secure stock reservation mechanisms during checkout to prevent over-selling and stock-outs.
- **Stateless Security:** UUID-based JWT authentication with a secure refresh token flow, allowing seamless session management.

## 🧰 Tech Stack
| Component | Technology |
| --- | --- |
| **Language** | Java 21 |
| **Framework** | Spring Boot (Web, Security, Data JPA) |
| **Database** | PostgreSQL 16 |
| **Migrations** | Flyway |
| **Security** | Spring Security + JJWT |
| **Mapping** | MapStruct |
| **Documentation**| SpringDoc OpenAPI (Swagger UI) |
| **Build Tool** | Gradle |
| **Deployment** | Docker & Docker Compose |

## 🏁 Getting Started (Local Development)

### 1. Prerequisites
- **Java 21** installed locally.
- **Docker** and **Docker Compose** for the database.

### 2. Environment Configuration
Duplicate the `.env.example` file (or create a `.env` file in the root directory) and populate your secrets:
```env
SECRET_TOKEN=DaKCkjGKOvTe4A9P8zF3R9OuTeghiMI6DUS9K3AHoCmRA8g5xdhLa3HAYd7bJkJy
ACCESS_TOKEN_EXPIRATION=3600000
REFRESH_TOKEN_EXPIRATION=604800000
```

### 3. Start Infrastructure
Run the PostgreSQL 16 database using Docker Compose:
```bash
docker-compose up -d
```

### 4. Run the Application
Start the Spring Boot server using the Gradle wrapper:
```bash
# On Unix/macOS:
./gradlew bootRun

# On Windows (PowerShell/CMD):
gradlew.bat bootRun
```
*Note: Flyway will automatically run on startup to initialize the schema and seed default data.*

### 5. Verify & Explore
- **Base URL:** `http://localhost:8080`
- **Swagger UI (API Docs):** `http://localhost:8080/swagger-ui.html`

## 📡 Core API Endpoints

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| `POST` | `/api/auth/register` | Register a new user account | No |
| `POST` | `/api/auth/login` | Authenticate and obtain JWT tokens | No |
| `POST` | `/api/auth/refresh-token` | Obtain a new access token | No |
| `GET` | `/api/catalogs` | Retrieve all catalogs | Yes |
| `GET` | `/api/products/{id}` | Get product details | Yes |
| `POST` | `/api/orders` | Checkout and create a new order | Yes |
| `PATCH`| `/api/orders/{id}` | Update order delivery status | Admin |
| `GET` | `/api/promotions/active`| Retrieve all currently active promos | No |
| `POST` | `/api/promotions` | Create a new promotion campaign | Admin |

> *For the complete list of endpoints and payload examples, refer to the Swagger UI or the provided Postman collection.*

## 🔐 Authentication & Seed Data
The API is secured via JWT. To access protected endpoints, requests must include the token in the `Authorization` header: `Bearer <your_token>`.

**🚀 Postman Automation:**
If you are using the provided Postman collection (`postman/stationery-api.json`), you do not need to copy and paste tokens manually. The collection includes automated scripts that extract the JWT from a successful `/api/auth/login` response and seamlessly inject it into the headers of all subsequent protected requests.

Flyway automatically seeds a default Admin user for quick testing:
- **Email:** `admin@system.com`
- **Password:** `admin123`

## 🧭 Architecture & Code Quality
- **Tactical Domain-Driven Design (DDD):**
    - **Rich Domain Model:** The `Order` entity serves as a true **Aggregate Root**. It fully encapsulates its internal state (no public setters) and exposes only behavior-rich business methods (e.g., `addItem`, `changeDeliveryStatus`).
    - **Value Objects:** Introduced `Money` (guarantees non-negative amounts and consistent currency) and `Address` (ensures non-empty values) to enforce business invariants directly at the type level, preventing invalid data instantiation.
    - **Domain Events Dispatcher:** Utilizes Spring Data's `AbstractAggregateRoot` to automatically register and dispatch domain events (e.g., `OrderCreatedEvent`, `OrderDeliveredEvent`) within the transactional boundary upon repository saves.
    - **Command Handler Pattern:** The complex order creation use case is isolated into a dedicated `CreateOrderCommandHandler`, strictly separating state-mutating commands from standard query operations.
- **Strategy Pattern:** Used extensively in the Pricing Service to cleanly decouple bulk, promotion, and loyalty discount rules.
- **Immutability:** Extensive use of Java `Record` classes for Data Transfer Objects (DTOs) and Domain Events to ensure thread safety and predictability.
- **Centralized Error Handling:** `GlobalExceptionHandler` intercepts domain exceptions (e.g., `IllegalArgumentException`, `IllegalStateException`) and returns standardized RFC 7807 problem details mapped to appropriate HTTP status codes (e.g., 400 Bad Request, 409 Conflict).
- **Clean Contracts:** MapStruct is utilized for strictly mapping boundaries between rich Domain Entities and API representations, seamlessly unpacking Value Objects into flat DTOs.
