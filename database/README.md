# SMARTBITE — DATABASE SCRIPTS & MIGRATIONS

This directory contains versioned Flyway database migration scripts for Microsoft SQL Server:

- `schema/V1__initial_schema.sql`: Contains the complete, idempotent, 27-table schema covering Authentication (RBAC), Customers, Staff, Riders, Menus, Customizations, Inventory, Orders, Line Items, Payments, Deliveries, Alerts, Notifications, Hours, and System Settings.
- `seed/V2__seed_data.sql`: Contains foundational seed data including default roles, permissions, menu categories, menu items, decorator options, inventory items, weekly operating hours, and system settings.

## Execution via Flyway

When the Spring Boot application starts, Flyway automatically scans `classpath:db/migration` and executes unapplied migrations in version order.

## Manual Execution (SSMS / sqlcmd)

To execute manually in Microsoft SQL Server Management Studio:
```sql
USE smartbite_unified;
GO
-- Run V1__initial_schema.sql
-- Run V2__seed_data.sql
```
