package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;

public class UpdateKitchenOrderRequest {

    private String status;

    @JsonAlias({"order_type", "orderType"})
    private String orderType;

    @JsonAlias({"table_number", "tableNumber"})
    private String tableNumber;

    @JsonAlias({"customer_name", "customerName"})
    private String customerName;

    @JsonAlias({"special_instructions", "specialInstructions"})
    private String specialInstructions;

    private List<CreateKitchenOrderRequest.ItemDto> items;

    public UpdateKitchenOrderRequest() {}

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    public List<CreateKitchenOrderRequest.ItemDto> getItems() { return items; }
    public void setItems(List<CreateKitchenOrderRequest.ItemDto> items) { this.items = items; }
}
