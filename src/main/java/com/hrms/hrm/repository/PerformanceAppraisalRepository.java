package com.hrms.hrm.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.PerformanceAppraisal;

import java.util.List;

@Repository
public interface PerformanceAppraisalRepository extends JpaRepository<PerformanceAppraisal, Long> {
    List<PerformanceAppraisal> findByEmployeeId(Long employeeId);

    List<PerformanceAppraisal> findByReviewerId(Long reviewerId);
}
