package com.smartbite.restaurant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "department_alerts")
public class DepartmentAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "order_number", length = 50)
    private String orderNumber;

    @Column(nullable = false, length = 50)
    private String department; // "Kitchen", "Delivery", "Inventory", "Floor"

    @Column(name = "supervisor_name", length = 100)
    private String supervisorName;

    @Column(name = "supervisor_role", length = 100)
    private String supervisorRole; // "Kitchen Supervisor", "Delivery Ride Coordinator", etc.

    @Column(name = "sender_name", length = 100)
    private String senderName = "Restaurant Operations Manager";

    /** e.g. URGENT, CRITICAL, HIGH — shown in the red banner badge */
    @Column(nullable = false, length = 30)
    private String priority = "URGENT";

    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String message;

    @Column(length = 100)
    private String title;

    @Column(length = 20)
    private String severity = "WARNING"; // INFO, WARNING, CRITICAL

    @Column(nullable = false)
    private boolean acknowledged = false;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "acknowledged_by", length = 100)
    private String acknowledgedBy;

    @Column(nullable = false)
    private boolean resolved = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public DepartmentAlert() {}

    public DepartmentAlert(String title, String message, String department, String severity) {
        this.title = title;
        this.message = message;
        this.department = department != null ? department : "Kitchen";
        this.severity = severity != null ? severity : "WARNING";
        this.priority = "URGENT";
        this.resolved = false;
        this.acknowledged = false;
        this.createdAt = LocalDateTime.now();
    }

    public DepartmentAlert(Long orderId, String orderNumber, String department,
                           String supervisorRole, String supervisorName,
                           String priority, String message, String senderName) {
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.department = department != null ? department : "Kitchen";
        this.supervisorRole = supervisorRole;
        this.supervisorName = supervisorName;
        this.priority = priority != null ? priority.toUpperCase() : "URGENT";
        this.message = message;
        this.title = priority + " Alert: " + (orderNumber != null ? orderNumber : department);
        this.severity = "CRITICAL";
        this.senderName = senderName != null ? senderName : "Restaurant Operations Manager";
        this.acknowledged = false;
        this.resolved = false;
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters / Setters ────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getSupervisorName() { return supervisorName; }
    public void setSupervisorName(String supervisorName) { this.supervisorName = supervisorName; }

    public String getSupervisorRole() { return supervisorRole; }
    public void setSupervisorRole(String supervisorRole) { this.supervisorRole = supervisorRole; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public boolean isAcknowledged() { return acknowledged; }
    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
        this.resolved = acknowledged; // keep both in sync
    }

    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }

    public String getAcknowledgedBy() { return acknowledgedBy; }
    public void setAcknowledgedBy(String acknowledgedBy) { this.acknowledgedBy = acknowledgedBy; }

    public boolean isResolved() { return resolved; }
    public void setResolved(boolean resolved) {
        this.resolved = resolved;
        this.acknowledged = resolved; // keep both in sync
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
