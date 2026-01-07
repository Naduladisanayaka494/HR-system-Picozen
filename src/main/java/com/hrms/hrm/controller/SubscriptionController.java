package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.Subscription;
import com.hrms.hrm.entity.SubscriptionPlan;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.SubscriptionService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/subscription-plans/public")
    public ResponseEntity<ApiResponse<List<SubscriptionPlan>>> getPublicPlans() {
        List<SubscriptionPlan> plans = subscriptionService.getActivePlans();
        return ResponseEntity.ok(ApiResponse.success("Plans retrieved successfully", plans));
    }

    @GetMapping("/subscription-plans")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<SubscriptionPlan>>> getAllPlans() {
        List<SubscriptionPlan> plans = subscriptionService.getAllPlans();
        return ResponseEntity.ok(ApiResponse.success("Plans retrieved successfully", plans));
    }

    @PostMapping("/subscription-plans")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<SubscriptionPlan>> createPlan(@RequestBody SubscriptionPlan plan) {
        SubscriptionPlan created = subscriptionService.createPlan(plan);
        return ResponseEntity.ok(ApiResponse.success("Plan created successfully", created));
    }

    @GetMapping("/subscription")
    public ResponseEntity<ApiResponse<Subscription>> getMySubscription(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Subscription subscription = subscriptionService.getSubscriptionByCompany(user.getCompany().getId());
        return ResponseEntity.ok(ApiResponse.success("Subscription retrieved successfully", subscription));
    }

    @GetMapping("/subscription/check-access/{moduleName}")
    public ResponseEntity<ApiResponse<Boolean>> checkModuleAccess(
            @PathVariable String moduleName,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        boolean hasAccess = subscriptionService.hasModuleAccess(user.getCompany().getId(), moduleName);
        return ResponseEntity.ok(ApiResponse.success("Access checked", hasAccess));
    }
}
