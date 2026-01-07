package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.Employee;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.EmployeeService;
import com.hrms.hrm.service.SubscriptionService;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final SubscriptionService subscriptionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<List<Employee>>> getAllEmployees(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        List<Employee> employees = employeeService.getEmployeesByCompany(user.getCompany().getId());
        return ResponseEntity.ok(ApiResponse.success("Employees retrieved successfully", employees));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully", employee));
    }

    @GetMapping("/employee-id/{employeeId}")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeByEmployeeId(@PathVariable String employeeId) {
        Employee employee = employeeService.getEmployeeByEmployeeId(employeeId);
        return ResponseEntity.ok(ApiResponse.success("Employee retrieved successfully", employee));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Employee>> createEmployee(
            @RequestBody Employee employee,
            @RequestParam String email,
            @RequestParam String password,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        // Check subscription limits
        long currentCount = employeeService.getEmployeeCountByCompany(user.getCompany().getId());
        var subscription = subscriptionService.getSubscriptionByCompany(user.getCompany().getId());

        if (currentCount >= subscription.getPlan().getMaxEmployees()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Employee limit reached for your subscription plan"));
        }

        employee.setCompany(user.getCompany());
        Employee created = employeeService.createEmployee(employee, email, password);
        return ResponseEntity.ok(ApiResponse.success("Employee created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Employee>> updateEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {
        Employee updated = employeeService.updateEmployee(id, employee);
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
    }
}
