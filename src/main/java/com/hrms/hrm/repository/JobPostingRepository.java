package com.hrms.hrm.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.JobPosting;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {
    Optional<JobPosting> findByJobId(String jobId);

    List<JobPosting> findByCompanyId(Long companyId);

    List<JobPosting> findByStatus(String status);

    List<JobPosting> findByCompanyIdAndStatus(Long companyId, String status);
}
