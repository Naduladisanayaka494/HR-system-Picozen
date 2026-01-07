package com.hrms.hrm.entity;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "performance_appraisals")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceAppraisal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * =========================
     * Relationships
     * =========================
     */

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    // Reviewer (Manager / HR)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private Employee reviewer;

    /*
     * =========================
     * Rating Criteria (1–5)
     * =========================
     */

    private Integer technicalSkillsRating;

    private Integer communicationRating;

    private Integer teamworkRating;

    private Integer productivityRating;

    private Integer leadershipRating;

    /*
     * =========================
     * Calculated
     * =========================
     */

    private Double overallRating;

    /*
     * =========================
     * Qualitative Feedback
     * =========================
     */

    @Column(length = 1000)
    private String strengths;

    @Column(length = 1000)
    private String areasOfImprovement;

    @Column(length = 1000)
    private String goals;

    @Column(length = 1000)
    private String comments;

    /*
     * =========================
     * Audit
     * =========================
     */

    private LocalDateTime appraisalDate;

    @PrePersist
    protected void onCreate() {
        appraisalDate = LocalDateTime.now();
    }
}
