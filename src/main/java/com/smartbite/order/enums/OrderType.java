package com.smartbite.order.enums;

public enum OrderType {
    DELIVERY,
    DINE_IN,
    TAKEAWAY;

    public String getLabel() {
        return switch (this) {
            case DELIVERY -> "Home Delivery";
            case DINE_IN -> "Dine In";
            case TAKEAWAY -> "Takeaway / Pickup";
        };
    }
}
