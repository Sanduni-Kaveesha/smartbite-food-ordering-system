package com.smartbite.restaurant.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Full view-model for a delayed order card on the /orders/delayed page
 * and the notification bell dropdown on the dashboard.
 *
 * Template accesses (delayed.html):
 *   dOrder.orderId, dOrder.orderNumber, dOrder.orderType, dOrder.tableNumber,
 *   dOrder.customerName, dOrder.delayMinutes, dOrder.elapsedMinutes,
 *   dOrder.expectedPrepMinutes, dOrder.totalAmount, dOrder.itemNames (String[]),
 *   dOrder.currentStaffName, dOrder.currentStaffRole,
 *   dOrder.staffChain (List<StaffChainStep>)
 *
 * Template accesses (dashboard.html notification bell):
 *   dOrder.orderId, dOrder.orderNumber, dOrder.delayMinutes,
 *   dOrder.currentStaffName, dOrder.itemNames (String[])
 */
public class DelayedOrderView {

    // ── Core identifiers ─────────────────────────────────────────────────────
    private Long orderId;
    private String orderNumber;
    private String orderType;        // e.g. "DINE_IN", "DELIVERY", "TAKEAWAY"
    private String tableNumber;
    private String customerName;

    // ── Timing ───────────────────────────────────────────────────────────────
    private long delayMinutes;
    private long elapsedMinutes;
    private long expectedPrepMinutes;

    // ── Financials & Items ────────────────────────────────────────────────────
    private BigDecimal totalAmount;
    private String[] itemNames;

    // ── Staff info ────────────────────────────────────────────────────────────
    private String currentStaffName;
    private String currentStaffRole;
    private List<StaffChainStep> staffChain;

    // ── Constructors ──────────────────────────────────────────────────────────
    public DelayedOrderView() {}

    /** Minimal constructor used by the dashboard notification bell */
    public DelayedOrderView(Long orderId, String orderNumber, long delayMinutes,
                            String currentStaffName, List<String> itemNames) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.delayMinutes = delayMinutes;
        this.currentStaffName = currentStaffName;
        this.itemNames = itemNames != null ? itemNames.toArray(new String[0]) : new String[0];
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public long getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(long delayMinutes) { this.delayMinutes = delayMinutes; }

    public long getElapsedMinutes() { return elapsedMinutes; }
    public void setElapsedMinutes(long elapsedMinutes) { this.elapsedMinutes = elapsedMinutes; }

    public long getExpectedPrepMinutes() { return expectedPrepMinutes; }
    public void setExpectedPrepMinutes(long expectedPrepMinutes) { this.expectedPrepMinutes = expectedPrepMinutes; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String[] getItemNames() { return itemNames; }
    public void setItemNames(String[] itemNames) { this.itemNames = itemNames; }

    public String getCurrentStaffName() { return currentStaffName; }
    public void setCurrentStaffName(String currentStaffName) { this.currentStaffName = currentStaffName; }

    public String getCurrentStaffRole() { return currentStaffRole; }
    public void setCurrentStaffRole(String currentStaffRole) { this.currentStaffRole = currentStaffRole; }

    public List<StaffChainStep> getStaffChain() { return staffChain; }
    public void setStaffChain(List<StaffChainStep> staffChain) { this.staffChain = staffChain; }

    // ── Inner: Staff chain step ───────────────────────────────────────────────
    /**
     * One entry in the staff assignment history chain for a delayed order.
     * Template: step.staffName, step.assignedAt, step.current, step.reason
     */
    public static class StaffChainStep {
        private String staffName;
        private LocalDateTime assignedAt;
        private boolean current;
        private String reason;  // null for original assignment; reason when reassigned

        public StaffChainStep() {}

        public StaffChainStep(String staffName, LocalDateTime assignedAt, boolean current, String reason) {
            this.staffName = staffName;
            this.assignedAt = assignedAt;
            this.current = current;
            this.reason = reason;
        }

        public String getStaffName() { return staffName; }
        public void setStaffName(String staffName) { this.staffName = staffName; }

        public LocalDateTime getAssignedAt() { return assignedAt; }
        public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

        public boolean isCurrent() { return current; }
        public void setCurrent(boolean current) { this.current = current; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
