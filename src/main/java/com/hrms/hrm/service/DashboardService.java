package com.hrms.hrm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.enums.AttendanceStatus;
import com.hrms.hrm.enums.LeaveStatus;
import com.hrms.hrm.repository.ApplicantRepository;
import com.hrms.hrm.repository.AttendanceRepository;
import com.hrms.hrm.repository.EmployeeRepository;
import com.hrms.hrm.repository.JobPostingRepository;
import com.hrms.hrm.repository.LeaveRepository;
import com.hrms.hrm.repository.PayrollRepository;
import com.hrms.hrm.repository.SaleRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final PayrollRepository payrollRepository;
    private final SaleRepository saleRepository;
    private final JobPostingRepository jobPostingRepository;
    private final ApplicantRepository applicantRepository;

    public Map<String, Object> getCompanyDashboard(Long companyId) {
        Map<String, Object> dashboard = new HashMap<>();

        // Employee statistics
        long totalEmployees = employeeRepository.countByCompanyId(companyId);
        dashboard.put("totalEmployees", totalEmployees);

        // Today's attendance
        LocalDate today = LocalDate.now();
        long presentToday = attendanceRepository.findByCompanyIdAndDate(companyId, today)
                .stream()
                .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                .count();
        dashboard.put("presentToday", presentToday);
        dashboard.put("absentToday", totalEmployees - presentToday);

        // Pending leaves
        long pendingLeaves = leaveRepository.findByCompanyIdAndStatus(companyId, LeaveStatus.PENDING).size();
        dashboard.put("pendingLeaves", pendingLeaves);

        // This month's payroll
        LocalDate now = LocalDate.now();
        BigDecimal monthlyPayroll = payrollRepository.findByCompanyIdAndMonthAndYear(
                companyId, now.getMonthValue(), now.getYear())
                .stream()
                .map(p -> p.getNetSalary())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        dashboard.put("monthlyPayroll", monthlyPayroll);

        // This month's sales
        LocalDate firstDayOfMonth = now.withDayOfMonth(1);
        LocalDate lastDayOfMonth = now.withDayOfMonth(now.lengthOfMonth());
        BigDecimal monthlySales = saleRepository.getTotalSalesByCompanyAndDateRange(
                companyId, firstDayOfMonth, lastDayOfMonth);
        dashboard.put("monthlySales", monthlySales);

        // Open job positions
        long openPositions = jobPostingRepository.findByCompanyIdAndStatus(companyId, "OPEN").size();
        dashboard.put("openPositions", openPositions);

        // New applicants this month
        long newApplicants = applicantRepository.findAll()
                .stream()
                .filter(a -> a.getAppliedAt().toLocalDate().isAfter(firstDayOfMonth.minusDays(1)))
                .count();
        dashboard.put("newApplicants", newApplicants);

        return dashboard;
    }

    public Map<String, Object> getEmployeeDashboard(Long employeeId) {
        Map<String, Object> dashboard = new HashMap<>();

        LocalDate now = LocalDate.now();
        LocalDate firstDayOfMonth = now.withDayOfMonth(1);
        LocalDate lastDayOfMonth = now.withDayOfMonth(now.lengthOfMonth());

        // Attendance this month
        long daysPresent = attendanceRepository.countByEmployeeIdAndStatusAndDateBetween(
                employeeId, AttendanceStatus.PRESENT, firstDayOfMonth, lastDayOfMonth);
        dashboard.put("daysPresent", daysPresent);

        // Leave balance
        int leavesUsed = leaveRepository.getTotalApprovedLeavesByEmployeeAndYear(
                employeeId, now.getYear());
        dashboard.put("leavesUsed", leavesUsed);
        dashboard.put("leavesRemaining", 21 - leavesUsed); // Assuming 21 annual leaves

        // Pending leave requests
        long pendingLeaves = leaveRepository.findByEmployeeIdAndStatus(
                employeeId, LeaveStatus.PENDING).size();
        dashboard.put("pendingLeaves", pendingLeaves);

        // This month's sales (if applicable)
        BigDecimal monthlySales = saleRepository.getTotalSalesByEmployeeAndDateRange(
                employeeId, firstDayOfMonth, lastDayOfMonth);
        dashboard.put("monthlySales", monthlySales);

        return dashboard;
    }
}
