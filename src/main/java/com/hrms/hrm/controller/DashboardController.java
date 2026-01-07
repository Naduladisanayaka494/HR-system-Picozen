package com.hrms.hrm.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.DashboardService;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/company")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCompanyDashboard(
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> dashboard = dashboardService.getCompanyDashboard(user.getCompany().getId());
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved successfully", dashboard));
    }

    @GetMapping("/employee")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEmployeeDashboard(
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        if (user.getEmployee() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("No employee profile found"));
        }

        Map<String, Object> dashboard = dashboardService.getEmployeeDashboard(user.getEmployee().getId());
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved successfully", dashboard));
    }
}
