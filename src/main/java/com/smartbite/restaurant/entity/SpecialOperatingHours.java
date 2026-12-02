package com.smartbite.restaurant.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "special_operating_hours")
public class SpecialOperatingHours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "special_date", nullable = false, unique = true)
    private LocalDate specialDate;

    @Column(name = "open_time", length = 10)
    private String openTime;

    @Column(name = "close_time", length = 10)
    private String closeTime;

    @Column(nullable = false)
    private boolean closed = false;

    @Column(length = 255)
    private String reason;

    public SpecialOperatingHours() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getSpecialDate() { return specialDate; }
    public void setSpecialDate(LocalDate specialDate) { this.specialDate = specialDate; }

    public String getOpenTime() { return openTime; }
    public void setOpenTime(String openTime) { this.openTime = openTime; }

    public String getCloseTime() { return closeTime; }
    public void setCloseTime(String closeTime) { this.closeTime = closeTime; }

    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
