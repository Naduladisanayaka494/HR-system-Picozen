package com.hrms.hrm.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Payroll;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    List<Payroll> findByEmployeeId(Long employeeId);

    Optional<Payroll> findByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);

    List<Payroll> findByMonthAndYear(Integer month, Integer year);

    @Query("SELECT p FROM Payroll p WHERE p.employee.company.id = :companyId AND p.month = :month AND p.year = :year")
    List<Payroll> findByCompanyIdAndMonthAndYear(@Param("companyId") Long companyId, @Param("month") Integer month,
            @Param("year") Integer year);
}
