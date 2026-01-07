package com.hrms.hrm.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.hrms.hrm.enums.PlanType;

@Entity
@Table(name = "subscription_plans")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private PlanType planType;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer maxEmployees;

    private Integer durationInDays; // e.g., 30, 365

    // Features
    private boolean dashboardAccess = true;
    private boolean attendanceModule = true;
    private boolean leaveModule = true;
    private boolean payrollModule = false;
    private boolean performanceModule = false;
    private boolean assetModule = false;
    private boolean messageModule = true;
    private boolean salesModule = false;
    private boolean locationTrackerModule = false;
    private boolean recruitmentModule = false;

    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
