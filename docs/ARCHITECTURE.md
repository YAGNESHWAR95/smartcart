# SmartCart System Architecture

## 1. Overview

SmartCart is a modular monolithic Java Full Stack e-commerce application built with:

- **Backend:** Java 21, Spring Boot 3.4, Spring Security (JWT), Spring Data MongoDB, Spring AI (`ChatClient`, `PromptTemplate`)
- **Database:** MongoDB (`smartcart` database — Community Server or MongoDB Atlas)
- **Frontend:** React 18, Vite, Tailwind CSS, React Router, Axios

No relational database (MySQL/PostgreSQL), JDBC, Hibernate, or JPA is used anywhere in the application.

## 2. High-Level Request Flow

```text
Customer / Admin (React + Vite)
          |
          | HTTP + JSON + Bearer JWT
          v
Spring Boot Controllers (REST API)
          |
          +--> Auth & Security (JwtAuthenticationFilter, BCrypt, RBAC)
          +--> Catalog Services (CategoryService, ProductService)
          +--> Shopping Services (CartService, OrderService)
          +--> Admin Service (AdminService)
          +--> AI Service (AiAssistantService -> ProductRetrievalService + StorePolicyService -> ChatClient)
          |
          v
Spring Data MongoDB (MongoRepository + MongoTemplate)
          |
          v
MongoDB Database (users, categories, products, carts, orders)
```

## 3. Backend Package Layout

```text
backend/src/main/java/com/smartcart/
├── SmartCartApplication.java
├── config/          # MongoConfig (Decimal128 converters, auditing), OpenApiConfig, DataSeeder
├── security/        # JwtService, JwtAuthenticationFilter, SecurityConfig, UserDetailsServiceImpl
├── exception/       # GlobalExceptionHandler, ApiError, domain exceptions
├── auth/            # AuthController, AuthService, RegisterRequest, LoginRequest, AuthResponse
├── user/            # User (@Document), Role, UserRepository, UserService, UserDto
├── category/        # Category (@Document), CategoryRepository, CategoryService, CategoryController
├── product/         # Product (@Document), ProductRepository, ProductService, ProductController
├── cart/            # Cart (@Document), CartItem (embedded), CartRepository, CartService, CartController
├── order/           # Order (@Document), OrderItem (embedded), OrderStatus, OrderService, OrderController
├── admin/           # AdminController, AdminService, DashboardStatsDto
└── ai/              # AiController, AiAssistantService, ProductRetrievalService, StorePolicyService, AiRateLimiter
```

## 4. Safe Checkout & Inventory Consistency

MongoDB multi-document transactions require a replica set or MongoDB Atlas cluster. To stay safe on both standalone local MongoDB and Atlas replica sets:

1. `OrderService.checkout()` validates cart items, active status, and available stock.
2. Each item's stock is decremented atomically using `MongoTemplate.findAndModify` with criteria `id == productId AND active == true AND stockQuantity >= quantity` and `$inc: { stockQuantity: -quantity }`.
3. If any item fails atomic reservation or order persistence fails, a compensating stock restoration restores all previously decremented items.
4. `OrderItem` stores snapshots of `productName`, `unitPrice`, and `lineTotal` so historical orders never change if an admin edits product prices later.
5. Cancelling an order (`OrderStatus.CANCELLED`) restores stock quantities back to `products`.
6. Optional `MongoTransactionManager` is enabled when `MONGODB_TRANSACTIONS_ENABLED=true`.
