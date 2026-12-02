package com.smartbite.staff.enums;

public enum StaffRole {
    CASHIER,
    WAITER,
    KITCHEN_STAFF,
    KITCHEN_SUPERVISOR,
    DELIVERY_STAFF,
    DELIVERY_COORDINATOR,
    INVENTORY_STAFF,
    INVENTORY_MANAGER,
    MANAGER;

    public String getLabel() {
        return switch (this) {
            case CASHIER -> "Cashier";
            case WAITER -> "Waiter";
            case KITCHEN_STAFF -> "Kitchen Staff";
            case KITCHEN_SUPERVISOR -> "Kitchen Supervisor";
            case DELIVERY_STAFF -> "Delivery Rider";
            case DELIVERY_COORDINATOR -> "Delivery Coordinator";
            case INVENTORY_STAFF -> "Inventory Staff";
            case INVENTORY_MANAGER -> "Inventory Manager";
            case MANAGER -> "Restaurant Manager";
        };
    }

    public String getDepartment() {
        return switch (this) {
            case KITCHEN_STAFF, KITCHEN_SUPERVISOR -> "Kitchen";
            case DELIVERY_STAFF, DELIVERY_COORDINATOR -> "Delivery";
            case INVENTORY_STAFF, INVENTORY_MANAGER -> "Inventory";
            default -> "Floor";
        };
    }

    public boolean isSupervisor() {
        return this == KITCHEN_SUPERVISOR || this == DELIVERY_COORDINATOR || this == INVENTORY_MANAGER;
    }
}
