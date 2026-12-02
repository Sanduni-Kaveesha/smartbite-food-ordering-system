package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartbite.order.entity.Order;
import com.smartbite.order.entity.OrderStatusHistory;
import com.smartbite.order.enums.OrderStatus;
import com.smartbite.order.enums.OrderType;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KitchenOrderResponse {

    private String id;

    @JsonProperty("orderNumber")
    private String orderNumber;

    @JsonProperty("orderType")
    private String orderType;

    @JsonProperty("tableNumber")
    private String tableNumber;

    @JsonProperty("customerName")
    private String customerName;

    @JsonProperty("customerPhone")
    private String customerPhone;

    private String status;

    @JsonProperty("specialInstructions")
    private String specialInstructions;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("acceptedAt")
    private String acceptedAt;

    @JsonProperty("preparingAt")
    private String preparingAt;

    @JsonProperty("readyAt")
    private String readyAt;

    @JsonProperty("completedAt")
    private String completedAt;

    @JsonProperty("cancelledAt")
    private String cancelledAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    @JsonProperty("prepDurationMinutes")
    private Long prepDurationMinutes;

    private List<KitchenOrderItemResponse> items = new ArrayList<>();

    public KitchenOrderResponse() {}

    public static KitchenOrderResponse from(Order order) {
        if (order == null) return null;

        KitchenOrderResponse r = new KitchenOrderResponse();
        r.setId(order.getId() != null ? order.getId().toString() : "");
        r.setOrderNumber(order.getOrderNumber() != null ? order.getOrderNumber() : (order.getId() != null ? order.getId().toString() : ""));

        String displayType = "Delivery";
        if (order.getOrderType() == OrderType.DINE_IN) {
            displayType = "Dine-in";
        } else if (order.getOrderType() == OrderType.TAKEAWAY) {
            displayType = "Takeaway";
        }
        r.setOrderType(displayType);

        String custName = order.getCustomerName();
        if ((custName == null || custName.isBlank()) && order.getCustomer() != null) {
            custName = order.getCustomer().getName();
        }
        r.setCustomerName(custName);
        r.setCustomerPhone(order.getCustomerPhone());
        r.setTableNumber(order.getTableNumber() != null ? order.getTableNumber() : "");

        String kanbanStatus = "NEW";
        OrderStatus os = order.getOrderStatus();
        if (os == OrderStatus.PREPARING) {
            kanbanStatus = "PREPARING";
        } else if (os == OrderStatus.READY || os == OrderStatus.ASSIGNED_FOR_DELIVERY || os == OrderStatus.OUT_FOR_DELIVERY) {
            kanbanStatus = "READY";
        } else if (os == OrderStatus.COMPLETED || os == OrderStatus.DELIVERED) {
            kanbanStatus = "COMPLETED";
        } else if (os == OrderStatus.CANCELLED) {
            kanbanStatus = "CANCELLED";
        } else {
            kanbanStatus = "NEW";
        }
        r.setStatus(kanbanStatus);

        r.setSpecialInstructions(order.getSpecialInstructions() != null ? order.getSpecialInstructions() : "");

        LocalDateTime placedTime = order.getCreatedAt();
        LocalDateTime prepTime = null;
        LocalDateTime readyTime = null;
        LocalDateTime compTime = null;
        LocalDateTime cancTime = null;

        if (order.getStatusHistory() != null) {
            for (OrderStatusHistory h : order.getStatusHistory()) {
                String st = h.getStatus() != null ? h.getStatus().toUpperCase() : "";
                if (st.contains("PREPARING") || st.contains("CONFIRMED")) {
                    if (prepTime == null || (h.getChangedAt() != null && h.getChangedAt().isBefore(prepTime))) {
                        prepTime = h.getChangedAt();
                    }
                }
                if (st.contains("READY")) {
                    if (readyTime == null || (h.getChangedAt() != null && h.getChangedAt().isBefore(readyTime))) {
                        readyTime = h.getChangedAt();
                    }
                }
                if (st.contains("COMPLETED") || st.contains("DELIVERED")) {
                    if (compTime == null || (h.getChangedAt() != null && h.getChangedAt().isAfter(compTime))) {
                        compTime = h.getChangedAt();
                    }
                }
                if (st.contains("CANCELLED")) {
                    if (cancTime == null || (h.getChangedAt() != null && h.getChangedAt().isAfter(cancTime))) {
                        cancTime = h.getChangedAt();
                    }
                }
            }
        }

        if (kanbanStatus.equals("COMPLETED") && compTime == null) {
            compTime = order.getUpdatedAt() != null ? order.getUpdatedAt() : placedTime;
        }

        long durationMins = 0;
        if (compTime != null) {
            LocalDateTime start = prepTime != null ? prepTime : placedTime;
            if (start != null) {
                durationMins = Math.max(0, Duration.between(start, compTime).toMinutes());
            }
        }
        r.setPrepDurationMinutes(durationMins);

        r.setCreatedAt(formatIso(placedTime));
        r.setAcceptedAt(formatIso(prepTime));
        r.setPreparingAt(formatIso(prepTime));
        r.setReadyAt(formatIso(readyTime));
        r.setCompletedAt(formatIso(compTime));
        r.setCancelledAt(formatIso(cancTime));
        r.setUpdatedAt(formatIso(order.getUpdatedAt()));

        List<KitchenOrderItemResponse> itemResponses = new ArrayList<>();
        if (order.getOrderItems() != null) {
            itemResponses = order.getOrderItems().stream()
                    .map(KitchenOrderItemResponse::from)
                    .collect(Collectors.toList());
        }
        r.setItems(itemResponses);

        return r;
    }

    private static String formatIso(LocalDateTime dt) {
        if (dt == null) return null;
        return dt.atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    @JsonProperty("order_number")
    public String getSnakeOrderNumber() { return orderNumber; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    @JsonProperty("order_type")
    public String getSnakeOrderType() { return orderType; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    @JsonProperty("table_number")
    public String getSnakeTableNumber() { return tableNumber; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    @JsonProperty("customer_name")
    public String getSnakeCustomerName() { return customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    @JsonProperty("customer_phone")
    public String getSnakeCustomerPhone() { return customerPhone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSpecialInstructions() { return specialInstructions; }
    public void setSpecialInstructions(String specialInstructions) { this.specialInstructions = specialInstructions; }

    @JsonProperty("special_instructions")
    public String getSnakeSpecialInstructions() { return specialInstructions; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @JsonProperty("created_at")
    public String getSnakeCreatedAt() { return createdAt; }

    public String getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(String acceptedAt) { this.acceptedAt = acceptedAt; }

    @JsonProperty("accepted_at")
    public String getSnakeAcceptedAt() { return acceptedAt; }

    public String getPreparingAt() { return preparingAt; }
    public void setPreparingAt(String preparingAt) { this.preparingAt = preparingAt; }

    @JsonProperty("preparing_at")
    public String getSnakePreparingAt() { return preparingAt; }

    public String getReadyAt() { return readyAt; }
    public void setReadyAt(String readyAt) { this.readyAt = readyAt; }

    @JsonProperty("ready_at")
    public String getSnakeReadyAt() { return readyAt; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }

    @JsonProperty("completed_at")
    public String getSnakeCompletedAt() { return completedAt; }

    public String getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(String cancelledAt) { this.cancelledAt = cancelledAt; }

    @JsonProperty("cancelled_at")
    public String getSnakeCancelledAt() { return cancelledAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @JsonProperty("updated_at")
    public String getSnakeUpdatedAt() { return updatedAt; }

    public Long getPrepDurationMinutes() { return prepDurationMinutes; }
    public void setPrepDurationMinutes(Long prepDurationMinutes) { this.prepDurationMinutes = prepDurationMinutes; }

    @JsonProperty("prep_duration_minutes")
    public Long getSnakePrepDurationMinutes() { return prepDurationMinutes; }

    public List<KitchenOrderItemResponse> getItems() { return items; }
    public void setItems(List<KitchenOrderItemResponse> items) { this.items = items; }
}
