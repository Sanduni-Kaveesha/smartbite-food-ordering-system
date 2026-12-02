package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class UpdateKitchenTaskRequest {

    private String status; // "ASSIGNED", "IN_PREPARATION", "READY", "COMPLETED", "CANCELLED"

    @JsonAlias({"staff_id", "staffId"})
    private Long staffId;

    private String priority;

    @JsonAlias({"estimated_minutes", "estimatedMinutes"})
    private Integer estimatedMinutes;

    private String instructions;

    public UpdateKitchenTaskRequest() {}

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getEstimatedMinutes() { return estimatedMinutes; }
    public void setEstimatedMinutes(Integer estimatedMinutes) { this.estimatedMinutes = estimatedMinutes; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
}
