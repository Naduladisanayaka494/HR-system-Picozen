package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hrms.hrm.dto.request.LoginRequest;
import com.hrms.hrm.dto.request.RegisterRequest;
import com.hrms.hrm.dto.response.AuthResponse;
import com.hrms.hrm.entity.Company;
import com.hrms.hrm.entity.Subscription;
import com.hrms.hrm.entity.SubscriptionPlan;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.enums.PlanType;
import com.hrms.hrm.enums.Role;
import com.hrms.hrm.enums.SubscriptionStatus;
import com.hrms.hrm.repository.CompanyRepository;
import com.hrms.hrm.repository.SubscriptionPlanRepository;
import com.hrms.hrm.repository.SubscriptionRepository;
import com.hrms.hrm.repository.UserRepository;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Find subscription plan
        PlanType planType = PlanType.valueOf(request.getPlanType().toUpperCase());
        SubscriptionPlan plan = subscriptionPlanRepository.findByPlanType(planType)
                .orElseThrow(() -> new RuntimeException("Subscription plan not found"));

        // Create company
        Company company = new Company();
        company.setName(request.getCompanyName());
        company.setRegistrationNumber(request.getRegistrationNumber());
        company.setAddress(request.getAddress());
        company.setCity(request.getCity());
        company.setCountry(request.getCountry());
        company.setEmail(request.getEmail());
        company = companyRepository.save(company);

        // Create subscription
        Subscription subscription = new Subscription();
        subscription.setCompany(company);
        subscription.setPlan(plan);
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusDays(plan.getDurationInDays()));
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscriptionRepository.save(subscription);

        // Create admin user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(Role.COMPANY_ADMIN);
        user.setCompany(company);
        user = userRepository.save(user);

        String jwtToken = jwtService.generateToken(user);

        return new AuthResponse(
                jwtToken,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                company.getId(),
                company.getName(),
                planType.name());
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check subscription status
        if (user.getCompany() != null) {
            Subscription subscription = subscriptionRepository.findByCompanyId(user.getCompany().getId())
                    .orElseThrow(() -> new RuntimeException("No subscription found"));

            if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
                throw new RuntimeException("Subscription is not active. Please renew your subscription.");
            }

            if (subscription.getEndDate().isBefore(LocalDate.now())) {
                subscription.setStatus(SubscriptionStatus.EXPIRED);
                subscriptionRepository.save(subscription);
                throw new RuntimeException("Subscription has expired. Please renew.");
            }
        }

        String jwtToken = jwtService.generateToken(user);

        String planType = null;
        if (user.getCompany() != null && user.getCompany().getSubscription() != null) {
            planType = user.getCompany().getSubscription().getPlan().getPlanType().name();
        }

        return new AuthResponse(
                jwtToken,
                "Bearer",
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().name(),
                user.getCompany() != null ? user.getCompany().getId() : null,
                user.getCompany() != null ? user.getCompany().getName() : null,
                planType);
    }
}
