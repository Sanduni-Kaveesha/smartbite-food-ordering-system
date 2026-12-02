# SMARTBITE — UNIFIED DATABASE DESIGN SPECIFICATION

**Database Platform:** Microsoft SQL Server 2019 / 2022  
**Target Catalog:** `smartbite_unified`  
**Migration Strategy:** Flyway Versioned Migrations (`V1__initial_schema.sql`, `V2__seed_data.sql`)  

---

## 1. Entity & Table Inventory

| Domain | Entity / Model | Database Table | Responsibility / Purpose |
| :--- | :--- | :--- | :--- |
| **Auth / Security** | `Role` | `roles` | Security roles (`ROLE_SYSTEM_ADMIN`, `ROLE_CUSTOMER`, etc.) |
| **Auth / Security** | `Permission` | `permissions` | Granular operational permissions (`USER_MANAGEMENT`, `ORDER_MANAGEMENT`) |
| **Auth / Security** | Role-Permission Join | `role_permissions` | Many-to-Many mapping of permissions granted to each role |
| **Auth / Security** | `User` | `users` | Central authentication identity with BCrypt hashed credentials |
| **Auth / Security** | User-Role Join | `user_roles` | Many-to-Many assignment of security roles to user accounts |
| **Customer** | `Customer` | `customers` | Customer profile, contact details, saved address & GPS coordinates |
| **Staff & Ops** | `Staff` | `staff` | Restaurant floor, kitchen, and delivery staff profiles |
| **Staff & Ops** | `StaffShift` | `staff_shifts` | Shift roster, assigned workstation, shift timing, and attendance status |
| **Dispatch** | `Rider` | `riders` | Fleet delivery riders with phone number and live availability toggle |
| **Menu** | `MenuCategory` | `menu_categories` | Hierarchical menu categorization (`Burgers`, `Pizza`, `Kottu`, etc.) |
| **Menu** | `MenuItem` | `menu_items` | Dishes, descriptions, base prices, dietary flags, prep times |
| **Menu** | `CustomizationOption`| `customization_options`| Decorator pattern options (sizes, crusts, toppings, spice levels) |
| **Inventory** | `InventoryItem` | `inventory_items` | Ingredients and stock levels, units, unit cost, reorder alert threshold |
| **Orders** | `Order` | `orders` | Canonical cross-system order lifecycle, delivery GPS, totals, notes |
| **Orders** | `OrderItem` | `order_items` | Line items attached to orders, quantities, unit prices, subtotals, notes |
| **Orders** | `OrderStatusHistory` | `order_status_history` | Audit trail of lifecycle status transitions with timestamps and actors |
| **Orders** | `OrderStaffAssignment`| `order_staff_assignments`| Operational assignment of kitchen chefs or floor staff to orders |
| **Payments** | `PaymentMethod` | `payment_methods` | Supported payment strategies (`CASH_ON_DELIVERY`, `PAYPAL`, `BANK_TRANSFER`) |
| **Payments** | `Payment` | `payments` | Transaction record, amount, status (`PENDING`, `PAID`, `FAILED`), reference |
| **Dispatch** | `Delivery` | `deliveries` | Dispatch tracking record, rider assignment, delivery address, timestamps |
| **Dispatch** | `Notification` | `notifications` | User and rider notifications generated via the Observer pattern |
| **Operations** | `DepartmentAlert` | `department_alerts` | Inter-departmental operational notices (Kitchen, Inventory, Delivery) |
| **Operations** | `StaffNotification` | `staff_notifications` | Broadcast announcements targeted at specific staff roles |
| **Operations** | `OperatingHours` | `operating_hours` | Regular weekly operating schedule (Monday through Sunday) |
| **Operations**| `SpecialOperatingHours`|`special_operating_hours`| Holiday and special exception schedule by specific calendar date |
| **Administration**| `SystemSetting` | `system_settings` | Dynamic platform configuration key-value pairs |
| **Administration**| `SystemErrorLog` | `system_error_logs` | Platform exception audits, error source, stack traces |

---

## 2. Relational Architecture Diagram

```mermaid
erDiagram
    users ||--o{ user_roles : "has"
    roles ||--o{ user_roles : "assigned to"
    roles ||--o{ role_permissions : "grants"
    permissions ||--o{ role_permissions : "mapped to"

    users ||--o| customers : "links to"
    users ||--o| staff : "links to"
    staff ||--o{ staff_shifts : "schedules"
    staff ||--o| riders : "operates as"

    menu_categories ||--o{ menu_items : "contains"
    menu_items ||--o{ customization_options : "customized by"

    customers ||--o{ orders : "places"
    staff ||--o{ orders : "manages"
    orders ||--o{ order_items : "contains"
    menu_items ||--o{ order_items : "references"
    orders ||--o{ order_status_history : "tracks"
    orders ||--o{ order_staff_assignments : "assigns"

    orders ||--|| payments : "paid via"
    payment_methods ||--o{ payments : "processed by"

    orders ||--o| deliveries : "dispatched as"
    riders ||--o{ deliveries : "fulfilled by"
```

---

## 3. Detailed Table Schema Definitions

### 3.1 `users`
- **Purpose:** Central authentication identity record.
- **Primary Key:** `id BIGINT IDENTITY(1,1)`
- **Columns:**
  - `username NVARCHAR(50) NOT NULL UNIQUE`
  - `email NVARCHAR(100) NOT NULL UNIQUE`
  - `password NVARCHAR(255) NOT NULL` (BCrypt hash)
  - `is_active BIT NOT NULL DEFAULT 1`
  - `created_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()`
  - `updated_at DATETIME2 NOT NULL DEFAULT SYSDATETIME()`

### 3.2 `roles` & `permissions`
- **Purpose:** Role-Based Access Control matrix.
- **Roles PK:** `id BIGINT IDENTITY(1,1)`, `name NVARCHAR(50) UNIQUE`
- **Permissions PK:** `id BIGINT IDENTITY(1,1)`, `name NVARCHAR(100) UNIQUE`
- **Role Permissions:** Composite PK `(role_id, permission_id)` referencing `roles(id)` and `permissions(id)` with cascade deletion.

### 3.3 `customers`
- **Purpose:** Customer profile and delivery location details.
- **Primary Key:** `customer_id BIGINT IDENTITY(1,1)`
- **Foreign Keys:** `user_id` → `users(id)` (ON DELETE SET NULL)
- **Columns:** `name`, `email UNIQUE`, `password`, `phone_number`, `address`, `latitude FLOAT`, `longitude FLOAT`, `created_at`.

### 3.4 `menu_categories` & `menu_items`
- **Purpose:** Restaurant catalog hierarchy with dietary flags and preparation time estimates.
- **Categories:** `category_id BIGINT IDENTITY(1,1) PK`, `name UNIQUE`, `description`, `display_order`, `active`.
- **Items:** `menu_item_id BIGINT IDENTITY(1,1) PK`, `category_id FK`, `name`, `description`, `price DECIMAL(10,2)`, `available BIT`, `is_vegetarian BIT`, `is_spicy BIT`, `preparation_time_minutes INT`, `image_url`.

### 3.5 `customization_options`
- **Purpose:** Backing storage for GoF Decorator pattern menu customizations.
- **Columns:** `id PK`, `menu_item_id FK`, `name`, `customization_group` (`SIZE`, `TOPPING`, `CRUST`, `SPICE_LEVEL`), `selection_mode` (`SINGLE`, `MULTIPLE`), `additional_price DECIMAL(10,2)`, `active BIT`.

### 3.6 `inventory_items`
- **Purpose:** Real-time restaurant pantry and ingredient stock tracking.
- **Columns:** `id PK`, `item_name`, `category`, `quantity INT`, `unit`, `price DECIMAL(10,2)`, `reorder_level INT`, `supplier`, `last_updated DATETIME2`.

### 3.7 `orders`
- **Purpose:** Unified cross-department order record used by Customer, Kitchen, Dispatch, and Restaurant Management.
- **Primary Key:** `order_id BIGINT IDENTITY(1,1)`
- **Foreign Keys:**
  - `customer_id` → `customers(customer_id)` (ON DELETE SET NULL)
  - `assigned_staff_id` → `staff(id)` (ON DELETE SET NULL)
- **Columns:**
  - `order_number NVARCHAR(50) NOT NULL UNIQUE` (Internal display: `#1035`)
  - `order_reference NVARCHAR(50) NOT NULL UNIQUE` (Public reference: `SB-20261005-0001`)
  - `order_type NVARCHAR(30) NOT NULL DEFAULT 'DELIVERY'` (`DINE_IN`, `DELIVERY`, `TAKEAWAY`)
  - `table_number NVARCHAR(20) NULL`
  - `customer_name NVARCHAR(100) NULL`
  - `customer_phone NVARCHAR(30) NULL`
  - `total_amount DECIMAL(12,2) NOT NULL`
  - `payment_status NVARCHAR(30) NOT NULL DEFAULT 'PENDING'` (`PENDING`, `PAID`, `FAILED`)
  - `order_status NVARCHAR(30) NOT NULL DEFAULT 'NEW'` (`NEW`, `CONFIRMED`, `PREPARING`, `READY`, `OUT_FOR_DELIVERY`, `DELIVERED`, `COMPLETED`, `CANCELLED`)
  - `delivery_address NVARCHAR(255) NULL`
  - `delivery_latitude FLOAT NULL`, `delivery_longitude FLOAT NULL`
  - `special_instructions NVARCHAR(MAX) NULL`
  - `estimated_completion_time DATETIME2 NULL`
  - `created_at DATETIME2`, `updated_at DATETIME2`

### 3.8 `order_items`
- **Columns:** `order_item_id PK`, `order_id FK`, `menu_item_id FK`, `menu_item_name`, `quantity INT`, `unit_price DECIMAL(10,2)`, `subtotal DECIMAL(10,2)`, `notes`.

### 3.9 `payment_methods` & `payments`
- **Purpose:** Multi-strategy financial transaction records.
- **Payment Methods:** `payment_method_id PK`, `code UNIQUE` (`CASH_ON_DELIVERY`, `PAYPAL`, `BANK_TRANSFER`), `name`, `active`, `display_order`.
- **Payments:** `payment_id PK`, `order_id UNIQUE FK`, `payment_method_id FK`, `amount DECIMAL(12,2)`, `status`, `transaction_reference`, `paid_at`, `created_at`.

### 3.10 `deliveries` & `riders`
- **Deliveries:** `id PK`, `order_id FK`, `rider_id FK`, `status` (`PENDING`, `ASSIGNED`, `PICKED_UP`, `DELIVERED`, `CANCELLED`), `delivery_address`, `created_at`, `completed_at`.
- **Riders:** `id PK`, `staff_id FK`, `name`, `phone`, `available BIT`.

### 3.11 Operational & System Administration
- **`staff` & `staff_shifts`:** Floor/kitchen personnel records and shift duty schedules.
- **`operating_hours` & `special_operating_hours`:** Weekly schedules and holiday closures.
- **`department_alerts` & `staff_notifications`:** Inter-departmental alerting channels.
- **`system_settings` & `system_error_logs`:** Global configuration parameters and unhandled exception auditing.
