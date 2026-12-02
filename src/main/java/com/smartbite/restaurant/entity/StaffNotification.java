package com.smartbite.restaurant.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "staff_notifications")
public class StaffNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String message;

    @Column(name = "target_role", nullable = false, length = 50)
    private String targetRole = "ALL";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "read_by_count", nullable = false)
    private int readByCount = 0;

    public StaffNotification() {}

    public StaffNotification(String title, String message, String targetRole) {
        this.title = title;
        this.message = message;
        this.targetRole = targetRole != null ? targetRole : "ALL";
        this.createdAt = LocalDateTime.now();
        this.readByCount = 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getReadByCount() { return readByCount; }
    public void setReadByCount(int readByCount) { this.readByCount = readByCount; }
}
