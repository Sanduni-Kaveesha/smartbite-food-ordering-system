package com.smartbite.restaurant.dto;

import java.time.LocalDateTime;

/**
 * View-model for the Live Activity feed on the dashboard.
 * The template accesses:
 *   activity.changedAt
 *   activity.order.orderNumber   → we inline orderNumber directly
 *   activity.status.name()       → StatusNameWrapper provides .name()
 */
public class ActivityFeedItem {

    private LocalDateTime changedAt;
    private OrderRef order;
    private StatusNameWrapper status;

    public ActivityFeedItem(LocalDateTime changedAt, String orderNumber, String statusName) {
        this.changedAt = changedAt;
        this.order = new OrderRef(orderNumber);
        this.status = new StatusNameWrapper(statusName != null ? statusName : "UNKNOWN");
    }

    public LocalDateTime getChangedAt() { return changedAt; }
    public OrderRef getOrder() { return order; }
    public StatusNameWrapper getStatus() { return status; }

    // ── Inner: lightweight order reference providing .orderNumber ────────────
    public static class OrderRef {
        private final String orderNumber;
        public OrderRef(String orderNumber) { this.orderNumber = orderNumber; }
        public String getOrderNumber() { return orderNumber; }
    }

    // ── Inner: pseudo-enum wrapper so .name() and .name().toLowerCase() work ─
    public static class StatusNameWrapper {
        private final String name;
        public StatusNameWrapper(String name) { this.name = name; }
        /** Called by Thymeleaf as activity.status.name() */
        public String name() { return name; }
        /** Also expose as a property for th:text="..." */
        public String getName() { return name; }
    }
}
