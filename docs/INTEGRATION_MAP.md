# SMARTBITE — SYSTEM INTEGRATION MAP & DATA FLOW

---

## 1. End-to-End Order Lifecycle Flow

```mermaid
flowchart TD
    A[Customer: Browse Menu & Select Items] --> B[Cart: Add Customizations & Session Review]
    B --> C[Checkout: Set Delivery Address & Coordinates]
    C --> D[Payment: Select Strategy COD, PayPal, Bank]
    D --> E[Order Service: Create Canonical Order #NEW]
    E --> F[Payment Service: Record Payment #PENDING/#PAID]
    F --> G[Restaurant Manager: Live Order Feed & Confirmation #CONFIRMED]
    G --> H[Inventory Service: Verify & Reserve Stock Levels]
    H --> I[Kitchen Supervisor: Live Prep Ticket Board #PREPARING]
    I --> J[Kitchen Supervisor: Ticket Marked Complete #READY]
    J --> K[Dispatch Coordinator: Assign Available Rider #ASSIGNED]
    K --> L[Rider Fleet: Pick Up Order #OUT_FOR_DELIVERY]
    L --> M[Notification Observer: Alert Customer via Notifications]
    M --> N[Rider Fleet: Handover & Mark #DELIVERED]
    N --> O[Manager / System: Final Reconciliation #COMPLETED]
```

---

## 2. Cross-Service Invocation Matrix

| Calling Service | Target Service | Integration Purpose | Method Invoked |
| :--- | :--- | :--- | :--- |
| `CustomerOrderService` | `PaymentService` | Process payment using chosen Strategy | `processPayment(order, paymentMethodCode, details)` |
| `CustomerOrderService` | `OrderService` | Create canonical unified order | `createOrder(customer, cart, request)` |
| `OrderService` | `InventoryService` | Check and deduct inventory when order confirmed | `deductOrderIngredients(orderItems)` |
| `KitchenService` | `OrderService` | Fetch active prep orders / update prep status | `updateStatus(orderId, OrderStatus.READY)` |
| `KitchenService` | `DispatchService` | Notify dispatch when order is ready | `createDeliveryTicket(order)` |
| `DispatchService` | `RiderService` | Find available rider & assign order | `assignRider(deliveryId, riderId)` |
| `DispatchService` | `NotificationService` | Trigger Observer updates on delivery status changes | `notifyDeliveryStatusChanged(delivery)` |
| `RestaurantDashboardService`| `OrderService` | Calculate live metrics, delayed orders | `getActiveOrders()`, `getDelayedOrders()` |
| `RestaurantDashboardService`| `SalesReportService` | Generate sales aggregations | `getSalesReport(startDate, endDate)` |
| `AdminUserService` | `AuthService` | Securely reset password, toggle active flag | `setUserActiveStatus(userId, active)` |
