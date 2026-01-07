package com.hrms.hrm.entity;



import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "asset_id", unique = true, nullable = false)
    private String assetId; // Unique asset identifier

    @Column(nullable = false)
    private String name;

    @Column
    private String category; // e.g., Laptop, Mobile, Furniture

    @Column
    private String status; // e.g., Assigned, Available, Maintenance

    @ManyToOne
    @JoinColumn(name = "assigned_to_id")
    private Employee assignedTo; // Employee entity, optional if not assigned

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "warranty_expiry_date")
    private LocalDate warrantyExpiryDate;

    @Column
    private String description;
}
