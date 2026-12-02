package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartbite.kitchen.entity.KitchenTask;

import java.time.format.DateTimeFormatter;

public class KitchenTaskResponse {

    private Long id;

    @JsonProperty("taskNumber")
    private String taskNumber;

    @JsonProperty("taskTitle")
    private String taskTitle;

    @JsonProperty("foodCategory")
    private String foodCategory;

    @JsonProperty("orderId")
    private Long orderId;

    @JsonProperty("orderNumber")
    private String orderNumber;

    @JsonProperty("staffId")
    private Long staffId;

    @JsonProperty("staffName")
    private String staffName;

    private String priority;
    private String status;

    @JsonProperty("estimatedMinutes")
    private Integer estimatedMinutes;

    private String instructions;

    @JsonProperty("assignedBy")
    private String assignedBy;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    public KitchenTaskResponse() {}

    public static KitchenTaskResponse from(KitchenTask task) {
        if (task == null) return null;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("hh:mm a, MMM dd");

        KitchenTaskResponse r = new KitchenTaskResponse();
        r.setId(task.getId());
        r.setTaskNumber(task.getTaskNumber());
        r.setTaskTitle(task.getTaskTitle());
        r.setFoodCategory(task.getFoodCategory());
        r.setOrderId(task.getOrder() != null ? task.getOrder().getId() : task.getId());
        r.setOrderNumber(task.getOrderNumber() != null ? task.getOrderNumber() : (task.getOrder() != null ? task.getOrder().getOrderNumber() : "General Prep"));
        r.setStaffId(task.getStaff() != null ? task.getStaff().getId() : null);
        r.setStaffName(task.getStaff() != null ? task.getStaff().getFullName() : "Unassigned");
        r.setPriority(task.getPriority());
        r.setStatus(task.getStatus());
        r.setEstimatedMinutes(task.getEstimatedMinutes() != null ? task.getEstimatedMinutes() : 15);
        r.setInstructions(task.getInstructions());
        r.setAssignedBy(task.getAssignedBy());
        r.setCreatedAt(task.getCreatedAt() != null ? task.getCreatedAt().format(dtf) : "");
        r.setUpdatedAt(task.getUpdatedAt() != null ? task.getUpdatedAt().format(dtf) : "");
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTaskNumber() { return taskNumber; }
    public void setTaskNumber(String taskNumber) { this.taskNumber = taskNumber; }

    @JsonProperty("task_number")
    public String getSnakeTaskNumber() { return taskNumber; }

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    @JsonProperty("task_title")
    public String getSnakeTaskTitle() { return taskTitle; }

    public String getFoodCategory() { return foodCategory; }
    public void setFoodCategory(String foodCategory) { this.foodCategory = foodCategory; }

    @JsonProperty("food_category")
    public String getSnakeFoodCategory() { return foodCategory; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    @JsonProperty("order_id")
    public Long getSnakeOrderId() { return orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    @JsonProperty("order_number")
    public String getSnakeOrderNumber() { return orderNumber; }

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }

    @JsonProperty("staff_id")
    public Long getSnakeStaffId() { return staffId; }

    public String getStaffName() { return staffName; }
    public void setStaffName(String staffName) { this.staffName = staffName; }

    @JsonProperty("staff_name")
    public String getSnakeStaffName() { return staffName; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    @JsonProperty("estimated_minutes")
    public Integer getSnakeEstimatedMinutes() { return estimatedMinutes; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getAssignedBy() { return assignedBy; }
    public void setAssignedBy(String assignedBy) { this.assignedBy = assignedBy; }

    @JsonProperty("assigned_by")
    public String getSnakeAssignedBy() { return assignedBy; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @JsonProperty("created_at")
    public String getSnakeCreatedAt() { return createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @JsonProperty("updated_at")
    public String getSnakeUpdatedAt() { return updatedAt; }
}
