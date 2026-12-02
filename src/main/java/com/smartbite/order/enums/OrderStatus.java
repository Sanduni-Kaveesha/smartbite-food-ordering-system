package com.smartbite.order.enums;

public enum OrderStatus {
    NEW,
    CONFIRMED,
    PREPARING,
    READY,
    ASSIGNED_FOR_DELIVERY,
    OUT_FOR_DELIVERY,
    DELIVERED,
    COMPLETED,
    CANCELLED;

    public String getLabel() {
        return switch (this) {
            case NEW -> "New Order";
            case CONFIRMED -> "Confirmed";
            case PREPARING -> "In Kitchen (Preparing)";
            case READY -> "Ready for Pickup/Delivery";
            case ASSIGNED_FOR_DELIVERY -> "Assigned to Rider";
            case OUT_FOR_DELIVERY -> "Out for Delivery";
            case DELIVERED -> "Delivered";
            case COMPLETED -> "Completed";
            case CANCELLED -> "Cancelled";
        };
    }

    public boolean isActive() {
        return this != DELIVERED && this != COMPLETED && this != CANCELLED;
    }
}
