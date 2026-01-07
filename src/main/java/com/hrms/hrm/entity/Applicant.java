package com.hrms.hrm.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "applicants")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Applicant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_posting_id", nullable = false)
    private JobPosting jobPosting;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    private String phone;
    private String address;

    @Column(columnDefinition = "TEXT")
    private String coverLetter;

    private String resumeUrl;

    private Integer experience; // Years of experience
    private String currentCompany;
    private String currentPosition;

    @Column(columnDefinition = "TEXT")
    private String skills;

    private String education;

    private String status = "APPLIED"; // APPLIED, SCREENING, INTERVIEW, OFFERED, REJECTED, HIRED

    @Column(columnDefinition = "TEXT")
    private String notes;

    private Integer rating; // 1-5

    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        appliedAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}