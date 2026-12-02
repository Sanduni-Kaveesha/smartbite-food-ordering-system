package com.smartbite.order.entity;

import com.smartbite.staff.entity.Staff;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_staff_assignments")
public class OrderStaffAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(name = "assigned_at", nullable = false)
    private LocalDateTime assignedAt = LocalDateTime.now();

    @Column(name = "role_at_assignment", length = 50)
    private String roleAtAssignment;

    public OrderStaffAssignment() {}

    public OrderStaffAssignment(Order order, Staff staff, String roleAtAssignment) {
        this.order = order;
        this.staff = staff;
        this.roleAtAssignment = roleAtAssignment;
        this.assignedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Staff getStaff() { return staff; }
    public void setStaff(Staff staff) { this.staff = staff; }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public String getRoleAtAssignment() { return roleAtAssignment; }
    public void setRoleAtAssignment(String roleAtAssignment) { this.roleAtAssignment = roleAtAssignment; }
}
