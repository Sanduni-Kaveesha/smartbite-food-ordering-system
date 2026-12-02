package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateKitchenTaskRequest {

    @NotBlank(message = "Task title is required")
    @JsonAlias({"task_title", "taskTitle"})
    private String taskTitle;

    @NotBlank(message = "Food category is required")
    @JsonAlias({"food_category", "foodCategory"})
    private String foodCategory;

    @JsonAlias({"order_id", "orderId"})
    private Long orderId;

    @JsonAlias({"order_number", "orderNumber"})
    private String orderNumber;

    @NotNull(message = "Assigned staff member is required")
    @JsonAlias({"staff_id", "staffId"})
    private Long staffId;

    private String priority = "NORMAL"; // "NORMAL", "HIGH", "URGENT"

    @JsonAlias({"estimated_minutes", "estimatedMinutes"})
    private Integer estimatedMinutes = 15;

    private String instructions;

    public CreateKitchenTaskRequest() {}

    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }

    public String getFoodCategory() { return foodCategory; }
    public void setFoodCategory(String foodCategory) { this.foodCategory = foodCategory; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
}
