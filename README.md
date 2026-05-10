# E-commerce Stationery API

![Java](https://img.shields.io/badge/Java-21-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.5-brightgreen.svg)
![Build Status](https://img.shields.io/badge/build-passing-brightgreen)

<details>
  <summary>Project Details</summary>
  <p>High-quality, modular Spring Boot backend for an e‑commerce stationery platform featuring advanced order management, cataloging, and promotions.</p>
</details>

## 🚀 Project Description

E-commerce Stationery API is a Spring Boot-based backend designed to manage catalogs, products, promotions, orders, and user accounts for a stationery-focused online store. The system emphasizes clean architecture, strong type safety, and a robust security model built around stateless JWT authentication.

Key characteristics:
- Stateless authentication using JWT with UUID-based subjects to support safe email changes.
- Rich domain model with catalogs, products, orders, and promotions.
- Centralized exception handling with unified JSON error responses.
- Clear separation of concerns between controllers, services, and data access layers.

## 🎯 Key Features
- Stateless, UUID-based JWT authentication with refresh flow.
- User profile management and password modification.
- Cascading pricing and loyalty tier logic via dedicated pricing strategies.
- Global exception handling returning consistent error payloads.
- OpenAPI/Swagger documentation for quick API exploration.
- DTOs with a mapping layer (MapStruct) to keep API contracts stable.

## 🧰 Tech Stack
| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.x (WebMVC, Security, Data JPA) |
| Persistence | Spring Data JPA, PostgreSQL |
| Database Migration | Flyway |
| API Documentation | SpringDoc OpenAPI UI |
| Security | Spring Security + jjwt (JWT) |
| Object Mapping | MapStruct |
| DTO Layer | DTOs (with Java Records where applicable) |
| Testing | JUnit 5, Spring Test |
| Build Tool | Gradle (Gradle Wrapper) |
| Logging | Spring Boot logging (default) |

> References: See source files for concrete implementations and mappings, e.g. [`SecurityConfig.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/config/SecurityConfig.java:1), [`JwtAuthFilter.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/auth/filter/JwtAuthFilter.java:1), [`CatalogController.java`](src/main/java/com/github/rudyevhenii/ecommerce_stationery_api/catalog/api/CatalogController.java:1).

## 🧭 Prerequisites
- Java 21
- Docker and Docker Compose
- Git
- Gradle Wrapper (included in the repo) for building and running locally
- PostgreSQL (provided via Docker in docker-compose.yml)

## 🏁 Getting Started (Run Locally)
1. Clone the repository
   - git clone <your-repo-url>
2. Copy env/config (optional but recommended)
   - Duplicate the example env file if present and populate necessary variables (e.g., JWT secret).
3. Start the database (via Docker Compose)
   - docker-compose up -d
   - This project runs PostgreSQL 16 inside a container named stationery-db as defined in docker-compose.yml.
4. Run the application
   - On Unix/macOS: ./gradlew bootRun
   - On Windows (PowerShell/CMD): gradlew.bat bootRun
5. Verify the API
   - Default base URL: http://localhost:8080
   - API docs: http://localhost:8080/swagger-ui.html or http://localhost:8080/v3/api-docs

Notes:
- The application uses Flyway migrations located under src/main/resources/db/migration to initialize schema and seed data.
- The Postgres connection in application.yaml points to localhost:5432; when running via Docker, ensure the app can reach the database container (e.g., via docker network) or tune the URL to the container host.

## 📡 API Endpoints Overview
The project exposes endpoints across Auth, Catalogs, Products, Promotions, Orders, and Users. The following table summarizes the primary endpoints and whether authentication is required. This table is derived from the Postman collection and the controller mappings in the codebase.

| Method | Endpoint | Description | Auth Required |
|---|---|---|---|
| POST | /api/auth/register | Register a new user account | No |
| POST | /api/auth/login | Authenticate and obtain tokens | No |
| POST | /api/auth/refresh-token | Refresh access token | No |
| GET | /api/catalogs | Get all catalogs | Yes |
| GET | /api/catalogs/{catalogId} | Get catalog by ID | Yes |
| POST | /api/catalogs | Create a catalog | Admin only |
| PUT | /api/catalogs/{catalogId} | Update a catalog | Admin only |
| DELETE | /api/catalogs/{catalogId} | Delete a catalog | Admin only |
| GET | /api/products | Get all products | Yes |
| GET | /api/products/{productId} | Get product by ID | Yes |
| POST | /api/products | Create a product | Admin only |
| PUT | /api/products/{productId} | Update a product | Admin only |
| PATCH | /api/products/{productId} | Patch a product | Admin only |
| GET | /api/promotions/active | Get all active promotions | No |
| GET | /api/promotions | Get all promotions | Admin only |
| GET | /api/promotions/{promotionId} | Get promotion by ID | Admin only |
| POST | /api/promotions | Create a promotion | Admin only |
| PATCH | /api/promotions/{promotionId} | Update a promotion | Admin only |
| PATCH | /api/promotions/{promotionId}/status | Change promotion status | Admin only |
| GET | /api/orders | Get current user orders | Yes |
| GET | /api/orders/all | Get all orders (admin) | Admin only |
| POST | /api/orders | Create a new order | Yes |
| GET | /api/orders/{orderId} | Get order details | Yes |
| PATCH | /api/orders/{orderId} | Update order status | Admin or appropriate role |
| GET | /api/users/{id} | Get user by ID | Authenticated |
| PUT | /api/users/{id} | Update user profile | Authenticated |

> Note: The project contains additional endpoints defined in the controllers. For a complete list, please consult the Postman collection: [`stationery-api.json`](postman/stationery-api.json:1).

## 🔐 Authentication Guide
1. Client authenticates by calling /api/auth/login with user credentials.
2. The response returns an access token (JWT) and a refresh token. The access token carries the user UUID as the subject.
3. Include the access token in every subsequent request using the Authorization header:
   - Authorization: Bearer <access_token>
4. When the access token expires, use the refresh-token endpoint to obtain a new access token.

## 🧭 Project Architecture & Best Practices
- DTO pattern with MapStruct for clean mapping between domain entities and API models.
- Use of Java Records for lightweight DTOs where appropriate to enforce immutability and readability.
- Centralized exception handling (GlobalExceptionHandler) to produce unified JSON error responses.
- Strict Controller/Service/Repository layering with clear responsibilities.
- Stateless security using JWT (JwtAuthFilter) and a dedicated JwtService for token operations.
- Comprehensive test coverage in tests (unit and integration) aligned with Spring Boot's test framework.


