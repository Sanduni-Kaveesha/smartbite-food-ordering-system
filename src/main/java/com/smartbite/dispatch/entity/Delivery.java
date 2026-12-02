package com.smartbite.dispatch.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartbite.order.entity.Order;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = true)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rider_id")
    private Rider rider;

    @Column(nullable = false, length = 50)
    private String status = "PENDING"; // PENDING, ASSIGNED, PICKED_UP, DELIVERED, CANCELLED

    @Column(name = "delivery_address", length = 255)
    private String deliveryAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Transient
    private Long orderId;

    @Transient
    private Long riderId;

    public Delivery() {}

    public Delivery(Order order, Rider rider, String status, String deliveryAddress) {
        this.order = order;
        this.rider = rider;
        this.status = status;
        this.deliveryAddress = deliveryAddress;
        this.createdAt = LocalDateTime.now();
        if (order != null) {
            this.orderId = order.getId();
        }
        if (rider != null) {
            this.riderId = rider.getId();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @JsonIgnore
    public Order getOrder() { return order; }
    public void setOrder(Order order) {
        this.order = order;
        if (order != null && this.orderId == null) {
            this.orderId = order.getId();
        }
    }

    public Rider getRider() { return rider; }
    public void setRider(Rider rider) {
        this.rider = rider;
        if (rider != null && this.riderId == null) {
            this.riderId = rider.getId();
        }
    }

    @JsonProperty("orderId")
    public Long getOrderId() {
        if (orderId != null) {
            return orderId;
        }
        if (order != null) {
            return order.getId();
        }
        return null;
    }

    @JsonProperty("orderId")
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    @JsonProperty("riderId")
    public Long getRiderId() {
        if (riderId != null) {
            return riderId;
        }
        if (rider != null) {
            return rider.getId();
        }
        return null;
    }

    @JsonProperty("riderId")
    public void setRiderId(Long riderId) {
        this.riderId = riderId;
    }

    @JsonProperty("riderName")
    public String getRiderName() {
        return rider != null ? rider.getName() : null;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = status;
        if ("DELIVERED".equalsIgnoreCase(status) && this.completedAt == null) {
            this.completedAt = LocalDateTime.now();
        }
    }

    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
