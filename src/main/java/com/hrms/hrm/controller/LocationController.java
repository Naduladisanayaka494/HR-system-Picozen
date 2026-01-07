package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.Location;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.LocationService;
import com.hrms.hrm.service.SubscriptionService;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
public class LocationController {

    private final LocationService locationService;
    private final SubscriptionService subscriptionService;

    private void checkAccess(Long companyId) {
        if (!subscriptionService.hasModuleAccess(companyId, "location")) {
            throw new RuntimeException("Location tracker module not available in your subscription plan");
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<Location>>> getAllLocations(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Location> locations = locationService.getAllLocations();
        return ResponseEntity.ok(ApiResponse.success("Locations retrieved successfully", locations));
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<Location>>> getLocationsByEmployee(
            @PathVariable Long employeeId,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Location> locations = locationService.getLocationsByEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Locations retrieved successfully", locations));
    }

    @GetMapping("/employee/{employeeId}/range")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<Location>>> getLocationsByTimeRange(
            @PathVariable Long employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Location> locations = locationService.getLocationsByEmployeeAndTimeRange(
                employeeId, startTime, endTime);
        return ResponseEntity.ok(ApiResponse.success("Locations retrieved successfully", locations));
    }

    @PostMapping("/track")
    public ResponseEntity<ApiResponse<Location>> trackLocation(
            @RequestBody Location location,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Location tracked = locationService.trackLocation(location);
        return ResponseEntity.ok(ApiResponse.success("Location tracked successfully", tracked));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteLocation(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        locationService.deleteLocation(id);
        return ResponseEntity.ok(ApiResponse.success("Location deleted successfully", null));
    }
}
