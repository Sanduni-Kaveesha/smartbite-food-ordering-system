package com.smartbite.kitchen.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartbite.staff.entity.Staff;

public class KitchenStaffMemberDto {

    private Long id;

    @JsonProperty("fullName")
    private String fullName;

    private String role;
    private String email;
    private String phone;
    private boolean active;

    @JsonProperty("primaryCategory")
    private String primaryCategory;

    @JsonProperty("activeTaskCount")
    private long activeTaskCount;

    public KitchenStaffMemberDto() {}

    public KitchenStaffMemberDto(Long id, String fullName, String role, String email, String phone,
                                 boolean active, String primaryCategory, long activeTaskCount) {
        this.id = id;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.primaryCategory = primaryCategory;
        this.activeTaskCount = activeTaskCount;
    }

    public static KitchenStaffMemberDto from(Staff staff, long activeTaskCount) {
        if (staff == null) return null;
        String category = "General Prep & Line Chef";
        String name = staff.getFullName() != null ? staff.getFullName().toLowerCase() : "";
        if (name.contains("kasun")) {
            category = "Burgers & Grills";
        } else if (name.contains("dinuka")) {
            category = "Pizza & Bakery";
        } else if (name.contains("nuwan")) {
            category = "Kottu & Asian Wok";
        } else if (name.contains("tharindu")) {
            category = "Rice, Mains & Curries";
        } else if (name.contains("malith")) {
            category = "Beverages, Salads & Cold Prep";
        }

        return new KitchenStaffMemberDto(
                staff.getId(),
                staff.getFullName(),
                staff.getRole() != null ? staff.getRole().getLabel() : "Kitchen Staff",
                staff.getEmail(),
                staff.getPhone(),
                staff.isActive(),
                category,
                activeTaskCount
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    @JsonProperty("full_name")
    public String getSnakeFullName() { return fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getPrimaryCategory() { return primaryCategory; }
    public void setPrimaryCategory(String primaryCategory) { this.primaryCategory = primaryCategory; }

    @JsonProperty("primary_category")
    public String getSnakePrimaryCategory() { return primaryCategory; }

    public long getActiveTaskCount() { return activeTaskCount; }
    public void setActiveTaskCount(long activeTaskCount) { this.activeTaskCount = activeTaskCount; }

    @JsonProperty("active_task_count")
    public long getSnakeActiveTaskCount() { return activeTaskCount; }
}
