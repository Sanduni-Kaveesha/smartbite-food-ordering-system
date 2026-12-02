# SMARTBITE — SYSTEM ARCHITECTURE SPECIFICATION

**Version:** 1.0.0  
**Pattern:** Modular Monolith Architecture  
**Technology Stack:** Java 17+, Spring Boot 3.3.4, Spring Security 6, Spring Data JPA, Hibernate, Thymeleaf, Microsoft SQL Server 2022, Flyway, Maven  

---

## 1. Architectural Philosophy

SmartBite is structured as a **Domain-Centric Modular Monolith**. Instead of fragmenting into separate distributed microservices with network serialization overhead and distributed transaction challenges, the application consolidates all six functional capabilities into distinct, cohesive domain modules within one unified Maven and Spring Boot container.

```
smartbite/
├── com.smartbite.SmartBiteApplication
├── com.smartbite.config/          # Central cross-cutting configuration & WebMvc
├── com.smartbite.security/        # Spring Security 6, RBAC, UserDetailsService, AuthFilter
├── com.smartbite.common/          # Global exceptions, standard response wrappers, utilities
├── com.smartbite.auth/            # Unified authentication, user management, registration
├── com.smartbite.customer/        # Customer ordering UI, session cart, profile management
├── com.smartbite.menu/            # Menu hierarchy, item management, Decorator pattern
├── com.smartbite.order/           # Canonical order domain, order lifecycle, items, status history
├── com.smartbite.payment/         # Payment domain, multi-strategy payment processors
├── com.smartbite.inventory/       # Ingredient stock control, low-stock threshold alerting
├── com.smartbite.kitchen/         # Kitchen order ticket display, preparation status pipeline
├── com.smartbite.dispatch/        # Dispatch assignment, rider fleet tracking, Observer notifications
├── com.smartbite.staff/           # Shift scheduling, staff stations, roster management
├── com.smartbite.restaurant/      # Restaurant manager dashboard, operating hours, alerts, analytics
└── com.smartbite.admin/           # Central administrative panel, system settings, error logs
```

---

## 2. Core Design Patterns

1. **Strategy Pattern (Payment Processing):**
   - Package: `com.smartbite.payment.strategy`
   - Interface: `PaymentStrategy` with `processPayment(Order, PaymentMethod)`
   - Concrete implementations: `CashOnDeliveryPaymentStrategy`, `PayPalPaymentStrategy`, `BankTransferPaymentStrategy`.
   - Dynamic selection: `PaymentProcessor` delegates cleanly based on `PaymentMethod.code`.

2. **Decorator Pattern (Menu Customization):**
   - Package: `com.smartbite.menu.decorator`
   - Component: `MenuItemComponent`
   - Concrete Component: `ConcreteMenuItem`
   - Decorators: `BaseDecorator`, `SizeDecorator`, `IngredientDecorator`.
   - Allows dynamic runtime price and description augmentation without entity bloat.

3. **Observer Pattern (Dispatch & Event-Driven Notifications):**
   - Package: `com.smartbite.dispatch.observer`
   - Interfaces: `Subject`, `Observer`
   - Concrete Subject: `DeliveryStatusSubject`
   - Concrete Observers: `NotificationObserver` generates and persists instant alerts to customers and riders upon lifecycle state transitions (`PENDING` → `ASSIGNED` → `PICKED_UP` → `DELIVERED`).

---

## 3. Security & Authorization Architecture

- Single canonical `SecurityFilterChain` in `com.smartbite.security.SecurityConfig`.
- Role-Based Access Control (RBAC) enforcing strict separation of concerns:
  - **Public / Anonymous:** `/`, `/menu/**`, `/login`, `/signup`, `/css/**`, `/js/**`, `/images/**`.
  - **Customer:** `/cart/**`, `/orders/checkout`, `/orders/my-orders`, `/profile/**`.
  - **Restaurant Manager:** `/dashboard/**`, `/manage/**`, `/reports/**`, `/staff/**`, `/hours/**`, `/menu/customizations/**`.
  - **Kitchen Supervisor:** `/kitchen/**`, `/api/kitchen/**`.
  - **Inventory Manager:** `/inventory/**`, `/api/inventory/**`.
  - **Delivery Coordinator & Rider:** `/dispatch/**`, `/rider/**`, `/api/deliveries/**`.
  - **System Admin:** `/admin/**`, `/api/admin/**`.
