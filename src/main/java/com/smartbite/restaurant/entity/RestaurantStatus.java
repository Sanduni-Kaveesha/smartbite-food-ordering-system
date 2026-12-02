package com.smartbite.restaurant.entity;

/**
 * Represents the current open/closed status of the restaurant.
 * Stored as a string in system_settings under key "RESTAURANT_STATUS".
 */
public enum RestaurantStatus {
    OPEN,
    CLOSED,
    TEMPORARILY_CLOSED
}
