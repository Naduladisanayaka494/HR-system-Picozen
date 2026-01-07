package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.Attendance;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.AttendanceService;
import com.hrms.hrm.service.SubscriptionService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final SubscriptionService subscriptionService;

    private void checkAccess(Long companyId) {
        if (!subscriptionService.hasModuleAccess(companyId, "attendance")) {
            throw new RuntimeException("Attendance module not available in your subscription plan");
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Attendance>>> getAllAttendance(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Attendance> attendance = attendanceService.getAllAttendance();
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByEmployee(
            @PathVariable Long employeeId,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Attendance> attendance = attendanceService.getAttendanceByEmployee(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    @GetMapping("/employee/{employeeId}/range")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByDateRange(
            @PathVariable Long employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Attendance> attendance = attendanceService.getAttendanceByDateRange(employeeId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<Attendance>> checkIn(
            @RequestBody Attendance attendance,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Attendance created = attendanceService.checkIn(attendance);
        return ResponseEntity.ok(ApiResponse.success("Checked in successfully", created));
    }

    @PutMapping("/check-out/{attendanceId}")
    public ResponseEntity<ApiResponse<Attendance>> checkOut(
            @PathVariable Long attendanceId,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Attendance updated = attendanceService.checkOut(attendanceId);
        return ResponseEntity.ok(ApiResponse.success("Checked out successfully", updated));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Attendance>> markAttendance(
            @RequestBody Attendance attendance,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Attendance created = attendanceService.markAttendance(attendance);
        return ResponseEntity.ok(ApiResponse.success("Attendance marked successfully", created));
    }

    @GetMapping("/company/today")
    public ResponseEntity<ApiResponse<List<Attendance>>> getTodayAttendance(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Attendance> attendance = attendanceService.getCompanyAttendanceByDate(
                user.getCompany().getId(), LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success("Today's attendance retrieved successfully", attendance));
    }
}
