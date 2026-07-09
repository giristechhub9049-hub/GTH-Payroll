package com.payroll.leave.model;

import java.time.LocalDateTime;

public class LeaveType {
    private Long id;
    private String name;
    private String description;
    private Integer daysAllowed;
    private Boolean isPaid;
    private LocalDateTime createdAt;

    // Constructors
    public LeaveType() {}

    public LeaveType(String name, String description, Integer daysAllowed, Boolean isPaid) {
        this.name = name;
        this.description = description;
        this.daysAllowed = daysAllowed;
        this.isPaid = isPaid;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDaysAllowed() {
        return daysAllowed;
    }

    public void setDaysAllowed(Integer daysAllowed) {
        this.daysAllowed = daysAllowed;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
