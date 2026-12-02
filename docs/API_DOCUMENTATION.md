# SMARTBITE — UNIFIED API DOCUMENTATION

---

## 1. Authentication & Account APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Permit All | Authenticate user and return session cookie / status |
| `POST` | `/api/auth/register` | Permit All | Register a new customer account |
| `GET` | `/api/auth/me` | Authenticated | Retrieve currently authenticated user profile |

---

## 2. Customer & Menu APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/menu` | Permit All | Retrieve list of all available menu items |
| `GET` | `/api/menu/categories` | Permit All | Retrieve active menu categories |
| `GET` | `/api/menu/items/{id}` | Permit All | Retrieve single menu item with customization options |
| `POST` | `/api/cart/add` | Permit All / Session | Add item and selected customizations to cart |
| `GET` | `/api/cart` | Permit All / Session | View current session shopping cart |
| `POST` | `/api/orders` | Customer | Place new order with delivery address & payment strategy |
| `GET` | `/api/orders/my-orders` | Customer | Retrieve customer order history |

---

## 3. Kitchen Supervisor APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/kitchen/orders` | `KITCHEN_SUPERVISOR`, `RESTAURANT_MANAGER` | Retrieve active kitchen tickets (`PREPARING`, `CONFIRMED`) |
| `GET` | `/api/kitchen/orders/{id}` | `KITCHEN_SUPERVISOR`, `RESTAURANT_MANAGER` | Retrieve ticket details with preparation notes |
| `PATCH`| `/api/kitchen/orders/{id}/status`| `KITCHEN_SUPERVISOR` | Update ticket status (`PREPARING` → `READY`) |
| `GET` | `/api/kitchen/stats` | `KITCHEN_SUPERVISOR`, `RESTAURANT_MANAGER` | Real-time kitchen KPIs (active tickets, avg prep time) |

---

## 4. Inventory Control APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/inventory` | `INVENTORY_MANAGER`, `RESTAURANT_MANAGER` | Retrieve all inventory items |
| `GET` | `/api/inventory/low-stock`| `INVENTORY_MANAGER`, `RESTAURANT_MANAGER` | Retrieve items below reorder threshold |
| `POST` | `/api/inventory` | `INVENTORY_MANAGER` | Create new inventory item |
| `PUT` | `/api/inventory/{id}` | `INVENTORY_MANAGER` | Update inventory item details |
| `POST` | `/api/inventory/{id}/restock`| `INVENTORY_MANAGER` | Restock ingredient quantity |
| `DELETE`| `/api/inventory/{id}`| `INVENTORY_MANAGER`, `SYSTEM_ADMIN` | Delete inventory item |

---

## 5. Dispatch & Delivery APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/deliveries` | `DELIVERY_COORDINATOR`, `RESTAURANT_MANAGER` | Retrieve delivery orders board |
| `POST` | `/api/deliveries/{id}/assign`| `DELIVERY_COORDINATOR` | Assign delivery order to a rider |
| `PATCH`| `/api/deliveries/{id}/status`| `RIDER`, `DELIVERY_COORDINATOR` | Update delivery status (`PICKED_UP`, `DELIVERED`) |
| `GET` | `/api/riders` | `DELIVERY_COORDINATOR` | Retrieve rider fleet and live availability |
| `PATCH`| `/api/riders/{id}/availability`| `RIDER`, `DELIVERY_COORDINATOR` | Toggle rider on-duty / off-duty |

---

## 6. Restaurant Operations & Administration APIs

| HTTP Method | Endpoint | Authorization | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/restaurant/dashboard` | `RESTAURANT_MANAGER` | Operations dashboard metrics and active live orders |
| `GET` | `/api/restaurant/reports/sales` | `RESTAURANT_MANAGER`, `SYSTEM_ADMIN` | Sales and revenue report metrics |
| `GET` | `/api/admin/users` | `SYSTEM_ADMIN` | Retrieve all system users |
| `PATCH`| `/api/admin/users/{id}/toggle-status` | `SYSTEM_ADMIN` | Activate or deactivate user account |
| `POST` | `/api/admin/users/{id}/reset-password` | `SYSTEM_ADMIN` | Reset user password securely |
| `GET` | `/api/admin/settings` | `SYSTEM_ADMIN` | Retrieve system settings |
| `PUT` | `/api/admin/settings/{key}` | `SYSTEM_ADMIN` | Update global system setting value |
