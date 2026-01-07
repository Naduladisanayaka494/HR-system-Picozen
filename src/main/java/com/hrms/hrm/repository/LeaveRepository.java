package com.hrms.hrm.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Leave;
import com.hrms.hrm.enums.LeaveStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    List<Leave> findByEmployeeId(Long employeeId);

    List<Leave> findByStatus(LeaveStatus status);

    List<Leave> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status);

    @Query("SELECT l FROM Leave l WHERE l.employee.company.id = :companyId AND l.status = :status")
    List<Leave> findByCompanyIdAndStatus(@Param("companyId") Long companyId, @Param("status") LeaveStatus status);

    @Query("SELECT COALESCE(SUM(l.numberOfDays), 0) FROM Leave l WHERE l.employee.id = :employeeId AND l.status = 'APPROVED' AND YEAR(l.startDate) = :year")
    Integer getTotalApprovedLeavesByEmployeeAndYear(@Param("employeeId") Long employeeId, @Param("year") int year);
}