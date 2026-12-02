# SMARTBITE — MODULE RESPONSIBILITIES & DOMAIN BOUNDARIES

---

## 1. Domain Directory Mapping

### `com.smartbite.auth`
- User authentication and authorization models (`User`, `Role`, `Permission`).
- Registration of new customer accounts.
- Password encoding and identity verification.

### `com.smartbite.customer`
- Customer-facing navigation, landing page, and catalog view.
- Client session-based shopping cart (`Cart`, `CartLine`, `CartSummary`).
- Delivery address selection with interactive Leaflet map GPS location picker.
- Customer order placement, review, order history, and account profile editing.

### `com.smartbite.menu`
- Hierarchical category and menu item catalog management (`MenuCategory`, `MenuItem`).
- Item pricing, dietary flags (vegetarian, spicy), availability toggling.
- Menu customization engine backed by the GoF Decorator pattern (`MenuItemComponent`, `SizeDecorator`, `IngredientDecorator`).

### `com.smartbite.order`
- Canonical order entity (`Order`, `OrderItem`, `OrderStatusHistory`).
- Cross-domain order lifecycle management (`NEW` → `CONFIRMED` → `PREPARING` → `READY` → `OUT_FOR_DELIVERY` → `DELIVERED` → `COMPLETED`).
- Unique reference generation (`orderNumber` for operational display, `orderReference` for public tracking).
- Audit trail recording for every status transition.

### `com.smartbite.payment`
- Multi-strategy payment processing (`PaymentMethod`, `Payment`).
- GoF Strategy Pattern implementation for `CASH_ON_DELIVERY`, `PAYPAL`, and `BANK_TRANSFER`.
- Transaction reconciliation and paid status updates.

### `com.smartbite.inventory`
- Ingredient stock tracking (`InventoryItem`).
- Real-time stock decrement upon order preparation.
- Restock workflow, low-stock threshold calculations, and supplier tracking.

### `com.smartbite.kitchen`
- Live kitchen queue display and ticket preparation board.
- Kitchen stats (total orders, orders in prep, orders ready, average prep duration).
- Preparation ticket transition from `CONFIRMED`/`PREPARING` to `READY`.

### `com.smartbite.dispatch`
- Delivery coordination board (`Delivery`).
- Rider fleet availability and assignment (`Rider`).
- Observer pattern implementation for real-time delivery notifications (`NotificationObserver`).

### `com.smartbite.staff`
- Staff roster records (`Staff`).
- Shift scheduling, assigned work stations, and attendance tracking (`StaffShift`).

### `com.smartbite.restaurant`
- Restaurant Operations Manager dashboard.
- Real-time live orders feed and delayed order detection (`DelayedOrderService`).
- Operating hours and holiday exception management (`OperatingHours`, `SpecialOperatingHours`).
- Department alerts and staff announcements (`DepartmentAlert`, `StaffNotification`).
- Daily, weekly, and monthly sales performance analytics (`SalesReportService`).

### `com.smartbite.admin`
- Central administrative console.
- User activation / deactivation and administrative password resets.
- Role and Permission matrix configuration.
- Global system settings and unhandled system exception logs.
