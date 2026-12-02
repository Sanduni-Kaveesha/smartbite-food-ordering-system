package com.smartbite.restaurant.dto;

import java.math.BigDecimal;

/**
 * Aggregated KPI stats for the Restaurant Manager Operations Dashboard.
 */
public class DashboardStats {

    // ── Top KPI row ─────────────────────────────────────────────────────────
    private int ordersToday;
    private int activeOrders;
    private int preparingOrders;
    private int completedOrders;
    private int readyOrders;
    private BigDecimal todayRevenue = BigDecimal.ZERO;
    private int staffOnDuty;
    private double avgPrepTime;

    // ── Live Operations: Kitchen ─────────────────────────────────────────────
    private int kitchenWaiting;
    private int kitchenPreparing;
    private int kitchenReady;
    private int kitchenDelayed;

    // ── Live Operations: Cashier ─────────────────────────────────────────────
    private int cashierOrdersToday;
    private int cashierPaid;
    private int cashierPending;

    // ── Live Operations: Delivery ────────────────────────────────────────────
    private int deliveryWaitingRider;
    private int deliveryOutForDelivery;
    private int deliveryDelivered;

    // ── Live Operations: Staff ───────────────────────────────────────────────
    private int staffScheduled;
    private int staffOnDutyCount;
    private int staffOnBreak;
    private int staffAbsent;

    // ── Warning flags ────────────────────────────────────────────────────────
    private boolean highOrderVolume;
    private boolean hasDelayedOrders;
    private int delayedOrderCount;

    // ── Getters / Setters ────────────────────────────────────────────────────

    public int getOrdersToday() { return ordersToday; }
    public void setOrdersToday(int ordersToday) { this.ordersToday = ordersToday; }

    public int getActiveOrders() { return activeOrders; }
    public void setActiveOrders(int activeOrders) { this.activeOrders = activeOrders; }

    public int getPreparingOrders() { return preparingOrders; }
    public void setPreparingOrders(int preparingOrders) { this.preparingOrders = preparingOrders; }

    public int getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(int completedOrders) { this.completedOrders = completedOrders; }

    public int getReadyOrders() { return readyOrders; }
    public void setReadyOrders(int readyOrders) { this.readyOrders = readyOrders; }

    public BigDecimal getTodayRevenue() { return todayRevenue; }
    public void setTodayRevenue(BigDecimal todayRevenue) { this.todayRevenue = todayRevenue; }

    public int getStaffOnDuty() { return staffOnDuty; }
    public void setStaffOnDuty(int staffOnDuty) { this.staffOnDuty = staffOnDuty; }

    public double getAvgPrepTime() { return avgPrepTime; }
    public void setAvgPrepTime(double avgPrepTime) { this.avgPrepTime = avgPrepTime; }

    public int getKitchenWaiting() { return kitchenWaiting; }
    public void setKitchenWaiting(int kitchenWaiting) { this.kitchenWaiting = kitchenWaiting; }

    public int getKitchenPreparing() { return kitchenPreparing; }
    public void setKitchenPreparing(int kitchenPreparing) { this.kitchenPreparing = kitchenPreparing; }

    public int getKitchenReady() { return kitchenReady; }
    public void setKitchenReady(int kitchenReady) { this.kitchenReady = kitchenReady; }

    public int getKitchenDelayed() { return kitchenDelayed; }
    public void setKitchenDelayed(int kitchenDelayed) { this.kitchenDelayed = kitchenDelayed; }

    public int getCashierOrdersToday() { return cashierOrdersToday; }
    public void setCashierOrdersToday(int cashierOrdersToday) { this.cashierOrdersToday = cashierOrdersToday; }

    public int getCashierPaid() { return cashierPaid; }
    public void setCashierPaid(int cashierPaid) { this.cashierPaid = cashierPaid; }

    public int getCashierPending() { return cashierPending; }
    public void setCashierPending(int cashierPending) { this.cashierPending = cashierPending; }

    public int getDeliveryWaitingRider() { return deliveryWaitingRider; }
    public void setDeliveryWaitingRider(int deliveryWaitingRider) { this.deliveryWaitingRider = deliveryWaitingRider; }

    public int getDeliveryOutForDelivery() { return deliveryOutForDelivery; }
    public void setDeliveryOutForDelivery(int deliveryOutForDelivery) { this.deliveryOutForDelivery = deliveryOutForDelivery; }

    public int getDeliveryDelivered() { return deliveryDelivered; }
    public void setDeliveryDelivered(int deliveryDelivered) { this.deliveryDelivered = deliveryDelivered; }

    public int getStaffScheduled() { return staffScheduled; }
    public void setStaffScheduled(int staffScheduled) { this.staffScheduled = staffScheduled; }

    public int getStaffOnDutyCount() { return staffOnDutyCount; }
    public void setStaffOnDutyCount(int staffOnDutyCount) { this.staffOnDutyCount = staffOnDutyCount; }

    public int getStaffOnBreak() { return staffOnBreak; }
    public void setStaffOnBreak(int staffOnBreak) { this.staffOnBreak = staffOnBreak; }

    public int getStaffAbsent() { return staffAbsent; }
    public void setStaffAbsent(int staffAbsent) { this.staffAbsent = staffAbsent; }

    public boolean isHighOrderVolume() { return highOrderVolume; }
    public void setHighOrderVolume(boolean highOrderVolume) { this.highOrderVolume = highOrderVolume; }

    public boolean isHasDelayedOrders() { return hasDelayedOrders; }
    public void setHasDelayedOrders(boolean hasDelayedOrders) { this.hasDelayedOrders = hasDelayedOrders; }

    public int getDelayedOrderCount() { return delayedOrderCount; }
    public void setDelayedOrderCount(int delayedOrderCount) { this.delayedOrderCount = delayedOrderCount; }
}
