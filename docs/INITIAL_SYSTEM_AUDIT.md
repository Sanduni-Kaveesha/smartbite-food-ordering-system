# SMARTBITE — INITIAL SYSTEM AUDIT & DISCOVERY REPORT

**Date:** 2026-10-05  
**Auditor:** Senior Software Architect & Integration Engineering Lead  
**Scope:** Full codebase audit of 6 SmartBite modular packages  

---

## 1. Executive Summary

The SmartBite ecosystem was supplied as six independently developed modules with varying architectural standards, database configurations, and security practices:
1. `smartbite-customer-module` (Base customer-facing web application)
2. `SmartBiteDispatch` (Order dispatch and delivery tracking)
3. `system admin` (System administrative console, role/permission management, system settings)
4. `inventory-control` (Ingredient and stock tracking)
5. `Kitchen management` / `kitchen supervisor` (Kitchen queue display and order preparation)
6. `restaurant operation manager` (Floor management, shift scheduling, live orders, sales analytics)

While all modules share the goal of running a modern restaurant platform, they suffered from significant fragmentation:
- **Package Inconsistencies:** `com.smartbite.customer`, `com.smartbite.dispatch`, `com.smartbite.backend`, `com.foodorder`, and `com.smartbite` were used concurrently.
- **Multiple Databases:** Disconnected databases (`SmartBiteDB`, `SmartBiteDispatchDB`, `smartbiteKitchen`, and `food_ordering_db`).
- **Duplicate Entities:** Disparate `Order`, `OrderItem`, `MenuItem`, `User`, `Staff`, and `Inventory` entities existed across multiple modules with divergent schemas and lifecycle enums.
- **Security Vulnerabilities:** Plaintext password handling (`NoOpPasswordEncoder`), hardcoded credentials, and lack of unified role-based authorization.

This document details the complete inventory, maps all duplicates and conflicts, and defines canonical choices for the consolidated architecture.

---

## 2. Module Inventory

| Module | Current Package Root | Main Responsibility | Controllers | Services | Entities / Models | Repositories | Database Config | Security Mechanism |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Customer** | `com.smartbite.customer` | Customer ordering, menu browsing, session cart, checkout with GPS picker, order tracking, payment processing (COD, PayPal, Bank Transfer). | 7 Controllers (`Auth`, `Cart`, `GlobalModelAttributes`, `Home`, `Menu`, `Order`, `Profile`) | 7 Services (`CartService`, `CustomerService`, `CustomerUserDetailsService`, `LocationService`, `MenuService`, `OrderService`, `PaymentService`) | `Customer`, `Category`, `MenuItem`, `Orders`, `OrderItem`, `Payment`, `PaymentMethod`, `OrderStatus`, `PaymentStatus` | 8 Repositories (`Customer`, `Category`, `MenuItem`, `MenuItemSpecifications`, `Order`, `OrderItem`, `Payment`, `PaymentMethod`) | SQL Server (`SmartBiteDB`) | Spring Security 6, `BCryptPasswordEncoder`, `ROLE_CUSTOMER` |
| **Restaurant Manager** | `com.smartbite` | Restaurant operations, live order status tracking, shift roster, staff management, decorator-based menu customizations, operating hours, sales reporting, department alerts. | 10 Controllers (`Auth`, `Dashboard`, `DepartmentAlertRest`, `LiveOrder`, `Menu`, `MenuCustomization`, `OperatingHours`, `SalesReport`, `StaffNotificationRest`, `StaffShift`) | 11 Services (`Dashboard`, `DelayedOrder`, `DepartmentAlert`, `MenuCustomization`, `Menu`, `OperatingHours`, `Order`, `RestaurantManagerDetails`, `SalesReport`, `StaffNotification`, `StaffShift`) | `Order`, `OrderItem`, `OrderStatusHistory`, `Staff`, `StaffShift`, `StaffNotification`, `RestaurantManager`, `MenuCategory`, `MenuItem`, `CustomizationOption`, `OperatingHours`, `SpecialOperatingHours`, `DepartmentAlert`, `OrderStaffAssignment` | 14 Repositories | SQL Server (`SmartBiteDB`) | Spring Security 6, `BCryptPasswordEncoder`, `ROLE_RESTAURANT_MANAGER` |
| **System Admin** | `com.smartbite.backend` | Central administrative controls, user status toggling, password resets, role-permission matrices, system settings, error logs, administrative performance & reports. | 6 REST Controllers (`AdminDashboard`, `AdminPerformance`, `AdminReport`, `AdminRole`, `AdminSettings`, `AdminUser`) | 3 Services (`AdminRoleService`, `AdminSettingsService`, `AdminUserService`) | `User`, `Role`, `Permission`, `SystemSetting`, `SystemErrorLog` | 5 Repositories | SQL Server (`SmartBiteDB`) | Spring Security, `BCryptPasswordEncoder`, `ROLE_SYSTEM_ADMIN` |
| **Kitchen Supervisor** | `com.smartbite.kitchen` | Kitchen dashboard, live preparation ticket display, preparation status transitions (`PREPARING` → `READY`), item-level preparation notes, kitchen KPI metrics. | 2 Controllers (`KitchenViewController`, `OrderController`) | 1 Service (`OrderService`) | `Order`, `OrderItem`, `OrderStatus`, `OrderType` | 2 Repositories (`OrderRepository`, `OrderItemRepository`) | SQL Server (`smartbiteKitchen`) | No Spring Security (CORS enabled for frontend) |
| **Dispatch / Delivery** | `com.smartbite.dispatch` | Delivery coordination, rider assignment, delivery order tracking, observer-based notifications, rider availability toggle. | 4 Controllers (`DeliveryController`, `LoginController`, `NotificationController`, `RiderController`) | 5 Services (`DeliveryService`, `NotificationService`, `RiderService`, `LoginService`, `CustomUserDetailsService`) | `Delivery`, `Rider`, `Notification`, `User` | 4 Repositories (`DeliveryRepository`, `RiderRepository`, `NotificationRepository`, `UserRepository`) | SQL Server (`SmartBiteDispatchDB`) | Spring Security with **`NoOpPasswordEncoder`** (Critical vulnerability), `ROLE_COORDINATOR`, `ROLE_RIDER` |
| **Inventory Control** | `com.foodorder` & `com.foodorder.inventory` | Stock inventory management, restock operations, low stock alerts, supplier and unit tracking. | 4 Duplicate Controllers (`InventoryController` in 2 packages, `InventoryRestController`, `InventoryViewController`) | 2 Services (`InventoryService` in root and inventory subpackage) | `Inventory` (sparse model) and `InventoryItem` (detailed model) | 2 Repositories (`InventoryRepository` in 2 packages) | MySQL (`food_ordering_db`) | No security |

---

## 3. Detailed Duplicate Functionality Analysis

### 3.1 Duplicate & Conflicting Entities

1. **Order Entity:**
   - `com.smartbite.customer.model.Orders`: Uses table `Orders`. Fields: `id`, `orderReference` (`SB-YYYYMMDD-XXXX`), `orderDate`, `status` (`OrderStatus`), `totalAmount`, `deliveryAddress`, `deliveryLatitude`, `deliveryLongitude`, `customer` (FK to `Customer`), `orderItems`, `payment`.
   - `com.smartbite.model.Order`: Uses table `orders`. Fields: `id`, `orderNumber` (`#1035`), `orderType` (`DINE_IN`, `DELIVERY`, `TAKEAWAY`), `customerName`, `tableNumber`, `customerPhone`, `totalAmount`, `paymentStatus`, `orderStatus`, `specialInstructions`, `assignedStaff`, `statusHistory`, `orderItems`.
   - `com.smartbite.kitchen.entity.Order`: Uses table `kitchen_orders` / `orders`. Fields: `id`, `orderNumber`, `tableNumber`, `orderType`, `status`, `specialInstructions`, `createdAt`, `updatedAt`, `orderItems`.
   - `com.smartbite.dispatch.entity.Delivery`: Uses `orderId` (Long reference) pointing to a foreign order table.
   - **Resolution:** Consolidate into a single canonical `com.smartbite.order.entity.Order` table `orders`. Merge fields: `orderNumber` / `orderReference`, `customer` relationship, `orderType`, `tableNumber`, `deliveryAddress`, `deliveryLatitude`, `deliveryLongitude`, `specialInstructions`, `assignedStaff`, `statusHistory`, `totalAmount`, `paymentStatus`, `orderStatus`, timestamps.

2. **OrderItem Entity:**
   - In Customer: `id`, `orders`, `menuItem`, `quantity`, `unitPrice`, `subtotal`.
   - In Restaurant Manager: `id`, `order`, `menuItem`, `quantity`, `unitPrice`.
   - In Kitchen: `id`, `menuItemName`, `quantity`, `notes`, `order`.
   - **Resolution:** Unified `OrderItem` referencing `Order` and canonical `MenuItem`, storing `quantity`, `unitPrice`, `subtotal`, and preparation `notes`.

3. **Menu Item & Category:**
   - Customer module: `MenuItem` (id, name, description, price, available, category). `Category` (id, name, description).
   - Restaurant Manager: `MenuItem` (id, name, description, price, available, category, isVegetarian, isSpicy, preparationTimeMinutes, customizations). `MenuCategory` (id, name, description, displayOrder, active).
   - **Resolution:** Retain the richer Restaurant Manager schema for `MenuItem` and `MenuCategory`, while maintaining full backward-compatibility with Customer module view queries and specifications.

4. **Inventory Item:**
   - `com.foodorder.entity.Inventory`: Bare schema (`inventoryID`, `quantityAvailable`, `minimumStockLevel`, `lastUpdated`, `assignedDate`, `inventoryManagerID`).
   - `com.foodorder.inventory.model.InventoryItem`: Rich schema (`id`, `itemName`, `category`, `quantity`, `unit`, `price`, `reorderLevel`, `supplier`, `lastUpdated`).
   - **Resolution:** Canonicalize on `InventoryItem` with table `inventory_items`. Add operational methods to check stock, reserve stock, deduct on kitchen order acceptance, and restock.

5. **User / Staff / Authentication Models:**
   - System Admin: `User` (id, username, email, password, isActive, Set<Role> roles). `Role` (id, name, Set<Permission> permissions).
   - Customer: `Customer` (customer_id, name, email, password, phoneNumber, address, latitude, longitude, createdAt).
   - Restaurant Manager: `RestaurantManager` (id, fullName, email, password, phone, role, active) and `Staff` (id, fullName, role, email, phone, active).
   - Dispatch: `User` (id, email, password, role, riderId) and `Rider` (id, name, phone, available).
   - **Resolution:** Unified identity model with `User`, `Role`, `Permission`, `Customer` (profile linked to User or standalone customer account), `Staff` (profile linked to User and role), and `Rider` (operational courier profile linked to Staff).

---

## 4. Conflicting Implementations & Canonical Decisions

| Area | Competing Implementations | Selected Canonical Implementation | Justification |
| :--- | :--- | :--- | :--- |
| **Order Lifecycle** | Customer: `PENDING`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `CANCELLED`<br>Restaurant: `NEW`, `CONFIRMED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY`, `COMPLETED`, `CANCELLED`<br>Kitchen: `RECEIVED`, `PREPARING`, `READY`, `SERVED` | **Unified Comprehensive Lifecycle:**<br>`NEW` → `CONFIRMED` → `PREPARING` → `READY` → `OUT_FOR_DELIVERY` → `DELIVERED` → `COMPLETED` (or `CANCELLED`) | Covers customer placement (`NEW`/`CONFIRMED`), kitchen preparation (`PREPARING`/`READY`), dispatch execution (`OUT_FOR_DELIVERY`/`DELIVERED`), and manager reconciliation (`COMPLETED`). |
| **Password Encoder** | Dispatch uses `NoOpPasswordEncoder`<br>Customer & Manager use `BCryptPasswordEncoder` | **`BCryptPasswordEncoder`** | `NoOpPasswordEncoder` stores passwords in plaintext, representing a severe security hazard. All modules must enforce BCrypt. |
| **Menu Customization** | Customer: flat menu items.<br>Restaurant: GoF Decorator pattern (`MenuItemComponent`, `SizeDecorator`, `IngredientDecorator`). | **Decorator Pattern Architecture** | Retains full design-pattern compliance and customization capabilities while rendering gracefully in the customer cart. |
| **Payment Handling** | Customer module: Strategy pattern (`CashOnDeliveryPayment`, `PayPalPayment`, `BankTransferPayment`). | **Strategy Pattern** | Highly extensible, clean architecture, maps cleanly to the `Payment` and `PaymentMethod` database entities. |
| **Dispatch Notifications**| Dispatch: Observer pattern (`DeliveryStatusSubject`, `NotificationObserver`). | **Observer Pattern** | Preserves event-driven delivery status updates to customers and riders. |

---

## 5. Architectural Normalization Plan

1. **Namespace Unification:** All classes will reside under `com.smartbite.*`.
2. **Database Engine:** Single Microsoft SQL Server database: `smartbite_unified`.
3. **Database Migration:** Flyway migration scripts in `database/schema/V1__initial_schema.sql` and `database/seed/V2__seed_data.sql`.
4. **Security Unification:** Single `SecurityFilterChain` with role-based routing, unified login page, and authenticated user principal.
