package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartbite.order.entity.OrderItem;

import java.math.BigDecimal;

public class KitchenOrderItemResponse {

    private String id;

    @JsonProperty("orderId")
    private String orderId;

    @JsonProperty("itemName")
    private String itemName;

    private int quantity;
    private String customization;

    @JsonProperty("unitPrice")
    private BigDecimal unitPrice;

    private BigDecimal subtotal;

    @JsonProperty("createdAt")
    private String createdAt;

    public KitchenOrderItemResponse() {}

    public KitchenOrderItemResponse(String id, String orderId, String itemName, int quantity,
                                    String customization, BigDecimal unitPrice, BigDecimal subtotal, String createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.customization = customization;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.createdAt = createdAt;
    }

    public static KitchenOrderItemResponse from(OrderItem item) {
        if (item == null) return null;
        KitchenOrderItemResponse r = new KitchenOrderItemResponse();
        r.setId(item.getId() != null ? item.getId().toString() : null);
        r.setOrderId(item.getOrder() != null && item.getOrder().getId() != null ? item.getOrder().getId().toString() : null);
        r.setItemName(item.getMenuItemName());
        r.setQuantity(item.getQuantity() != null ? item.getQuantity() : 1);
        r.setCustomization(item.getNotes());
        r.setUnitPrice(item.getUnitPrice());
        r.setSubtotal(item.getSubtotal());
        return r;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    @JsonProperty("order_id")
    public String getSnakeOrderId() { return orderId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    @JsonProperty("item_name")
    public String getSnakeItemName() { return itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getCustomization() { return customization; }
    public void setCustomization(String customization) { this.customization = customization; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    @JsonProperty("unit_price")
    public BigDecimal getSnakeUnitPrice() { return unitPrice; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @JsonProperty("created_at")
    public String getSnakeCreatedAt() { return createdAt; }
}
