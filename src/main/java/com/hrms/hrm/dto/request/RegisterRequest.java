package com.hrms.hrm.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String companyName;

    private String registrationNumber;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String fullName;

    private String phoneNumber;
    private String address;
    private String city;
    private String country;

    @NotBlank
    private String planType; // BASIC, STANDARD, PREMIUM, ENTERPRISE
}