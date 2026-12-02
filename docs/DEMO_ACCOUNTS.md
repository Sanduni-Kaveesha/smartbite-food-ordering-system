# SMARTBITE — DEMO & DEVELOPMENT ACCOUNTS

> **Note:** The following accounts are intended for local development, integration testing, and academic evaluation. Login credentials are not published in this repository. Production environments must use securely managed credentials.

## Pre-Configured Demo Roles

| Role | Username | Purpose & Operational Access | Dashboard URL |
|---|---|---|---|
| System Administrator | `sithupa_admin` | User management, permissions, system settings and administration | `/admin/dashboard` |
| Restaurant Manager | `manager` | Restaurant operations, menu management, staff shifts and sales analytics | `/dashboard` |
| Kitchen Supervisor | `kitchen` | Kitchen preparation queue and order preparation status | `/kitchen` |
| Inventory Manager | `inventory` | Stock tracking, low-stock alerts and supplier management | `/inventory` |
| Delivery Coordinator | `dispatch` | Order dispatch, rider availability and delivery assignments | `/dispatch` |
| Delivery Rider | `rider1` | Delivery management and delivery status updates | `/rider/dashboard` |
| Registered Customer | `customer` | Food ordering, cart, order tracking and order history | `/menu` and `/orders/history` |

## Authentication Mechanism

- **Unified Login Endpoint:** `/login`
- **Form Parameters:** `username` and `password`
- **Login Identifier:** Username or email address, depending on account configuration.
- **Authentication:** Spring Security
- **Password Storage:** BCrypt password hashing

## Role-Based Redirection

| Role | Dashboard |
|---|---|
| System Administrator | `/admin/dashboard` |
| Restaurant Manager | `/dashboard` |
| Kitchen Supervisor | `/kitchen` |
| Inventory Manager | `/inventory` |
| Delivery Coordinator | `/dispatch` |
| Delivery Rider | `/rider/dashboard` |
| Registered Customer | `/menu` |

> Demo credentials should be shared separately for authorised local evaluation only. Never use development credentials in a production environment.
