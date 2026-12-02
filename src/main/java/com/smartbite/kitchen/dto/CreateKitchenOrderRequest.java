package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

public class CreateKitchenOrderRequest {

    @NotBlank(message = "Order number is required")
    @JsonAlias({"order_number", "orderNumber"})
    private String orderNumber;

    @NotBlank(message = "Order type is required")
    @JsonAlias({"order_type", "orderType"})
    private String orderType;

    @JsonAlias({"table_number", "tableNumber"})
    private String tableNumber;

    @JsonAlias({"customer_name", "customerName"})
    private String customerName;

    @JsonAlias({"special_instructions", "specialInstructions"})
    private String specialInstructions;

    private String status;

    private List<ItemDto> items = new ArrayList<>();

    public CreateKitchenOrderRequest() {}

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<ItemDto> getItems() { return items; }
    public void setItems(List<ItemDto> items) { this.items = items; }

    public static class ItemDto {
        @JsonAlias({"item_name", "itemName"})
        private String itemName;

        private Integer quantity = 1;

        private String customization;

        public ItemDto() {}

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }

        public String getCustomization() { return customization; }
        public void setCustomization(String customization) { this.customization = customization; }
    }
}
