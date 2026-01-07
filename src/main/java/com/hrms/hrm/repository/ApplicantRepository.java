package com.hrms.hrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hrms.hrm.entity.Applicant;

import java.util.List;

@Repository
public interface ApplicantRepository extends JpaRepository<Applicant, Long> {
    List<Applicant> findByJobPostingId(Long jobPostingId);

    List<Applicant> findByStatus(String status);

    List<Applicant> findByJobPostingIdAndStatus(Long jobPostingId, String status);
}
