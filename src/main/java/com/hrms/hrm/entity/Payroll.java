package com.hrms.hrm.entity;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payrolls", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "employee_id", "month", "year" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Payroll {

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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    /*
     * =========================
     * Payroll Period
     * =========================
     */

    @Column(nullable = false)
    private Integer month; // 1 - 12

    @Column(nullable = false)
    private Integer year;

    /*
     * =========================
     * Earnings
     * =========================
     */

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basicSalary;

    @Column(precision = 12, scale = 2)
    private BigDecimal allowances = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal overtimeAmount = BigDecimal.ZERO;

    /*
     * =========================
     * Deductions
     * =========================
     */

    @Column(precision = 12, scale = 2)
    private BigDecimal epfEmployee = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal epfEmployer = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal etfEmployer = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal apit = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal otherDeductions = BigDecimal.ZERO;

    /*
     * =========================
     * Net Salary
     * =========================
     */

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal netSalary;

    /*
     * =========================
     * Status & Audit
     * =========================
     */

    private Boolean paid = false;

    private LocalDateTime generatedAt;

    private LocalDateTime paidAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }
}
