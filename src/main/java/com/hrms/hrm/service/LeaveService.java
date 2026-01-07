package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Leave;
import com.hrms.hrm.enums.LeaveStatus;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.LeaveRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;

    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }

    public List<Leave> getLeavesByEmployee(Long employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    public List<Leave> getPendingLeaves(Long companyId) {
        return leaveRepository.findByCompanyIdAndStatus(companyId, LeaveStatus.PENDING);
    }

    public Leave getLeaveById(Long id) {
        return leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Leave not found"));
    }

    public Leave applyLeave(Leave leave) {
        // Calculate number of days
        long days = ChronoUnit.DAYS.between(leave.getStartDate(), leave.getEndDate()) + 1;
        leave.setNumberOfDays((int) days);
        leave.setStatus(LeaveStatus.PENDING);
        return leaveRepository.save(leave);
    }

    public Leave approveLeave(Long leaveId, Long approverId, String remarks) {
        Leave leave = getLeaveById(leaveId);
        leave.setStatus(LeaveStatus.APPROVED);
        leave.setApprovedBy(leave.getEmployee().getManager());
        leave.setApprovedAt(LocalDateTime.now());
        leave.setApprovalRemarks(remarks);
        return leaveRepository.save(leave);
    }

    public Leave rejectLeave(Long leaveId, Long approverId, String remarks) {
        Leave leave = getLeaveById(leaveId);
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setApprovedBy(leave.getEmployee().getManager());
        leave.setApprovedAt(LocalDateTime.now());
        leave.setApprovalRemarks(remarks);
        return leaveRepository.save(leave);
    }

    public Integer getTotalLeavesUsed(Long employeeId, int year) {
        return leaveRepository.getTotalApprovedLeavesByEmployeeAndYear(employeeId, year);
    }
}
