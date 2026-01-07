package com.hrms.hrm.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique employee code (EMP001, HR002, etc.)
    @Column(name = "employee_id", unique = true, nullable = false)
    private String employeeId;

    /*
     * =========================
     * Relationships
     * =========================
     */

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    // Reporting manager (self-reference)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    /*
     * =========================
     * Job Information
     * =========================
     */

    private String designation;

    private LocalDate dateOfBirth;

    private String gender;

    private String address;

    /*
     * =========================
     * Emergency Contact
     * =========================
     */

    private String emergencyContactName;

    private String emergencyContact;

    /*
     * =========================
     * Salary & Bank Details
     * =========================
     */

    private Double basicSalary;

    private String bankName;

    private String bankAccountNumber;

    /*
     * =========================
     * Statutory Details
     * =========================
     */

    private String epfNumber;

    private String etfNumber;

    /*
     * =========================
     * Status
     * =========================
     */

    private boolean active = true;
}
