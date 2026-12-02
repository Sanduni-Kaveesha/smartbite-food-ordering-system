package com.smartbite.restaurant.dto;

/**
 * View-model for staff available for order reassignment.
 * Template accesses: staff.staffId, staff.fullName, staff.department,
 *                    staff.role, staff.currentStation, staff.activeAssignedOrders
 */
public class StaffAssignmentView {

    private Long staffId;
    private String fullName;
    private String department;
    private String role;
    private String currentStation;
    private int activeAssignedOrders;

    public StaffAssignmentView() {}

    public StaffAssignmentView(Long staffId, String fullName, String department,
                               String role, String currentStation, int activeAssignedOrders) {
        this.staffId = staffId;
        this.fullName = fullName;
        this.department = department;
        this.role = role;
        this.currentStation = currentStation;
        this.activeAssignedOrders = activeAssignedOrders;
    }

    public Long getStaffId() { return staffId; }
    public void setStaffId(Long staffId) { this.staffId = staffId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCurrentStation() { return currentStation; }
    public void setCurrentStation(String currentStation) { this.currentStation = currentStation; }

    public int getActiveAssignedOrders() { return activeAssignedOrders; }
    public void setActiveAssignedOrders(int activeAssignedOrders) { this.activeAssignedOrders = activeAssignedOrders; }
}
