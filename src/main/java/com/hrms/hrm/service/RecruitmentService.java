package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Applicant;
import com.hrms.hrm.entity.JobPosting;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.ApplicantRepository;
import com.hrms.hrm.repository.JobPostingRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecruitmentService {

    private final JobPostingRepository jobPostingRepository;
    private final ApplicantRepository applicantRepository;

    // Job Posting methods
    public List<JobPosting> getAllJobPostings() {
        return jobPostingRepository.findAll();
    }

    public List<JobPosting> getJobPostingsByCompany(Long companyId) {
        return jobPostingRepository.findByCompanyId(companyId);
    }

    public List<JobPosting> getOpenJobPostings() {
        return jobPostingRepository.findByStatus("OPEN");
    }

    public JobPosting getJobPostingById(Long id) {
        return jobPostingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
    }

    public JobPosting createJobPosting(JobPosting jobPosting) {
        jobPosting.setJobId("JOB-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        jobPosting.setPostedDate(LocalDate.now());
        jobPosting.setStatus("OPEN");
        return jobPostingRepository.save(jobPosting);
    }

    public JobPosting updateJobPosting(Long id, JobPosting jobPostingDetails) {
        JobPosting jobPosting = getJobPostingById(id);

        jobPosting.setTitle(jobPostingDetails.getTitle());
        jobPosting.setDescription(jobPostingDetails.getDescription());
        jobPosting.setRequirements(jobPostingDetails.getRequirements());
        jobPosting.setResponsibilities(jobPostingDetails.getResponsibilities());
        jobPosting.setLocation(jobPostingDetails.getLocation());
        jobPosting.setEmploymentType(jobPostingDetails.getEmploymentType());
        jobPosting.setSalaryMin(jobPostingDetails.getSalaryMin());
        jobPosting.setSalaryMax(jobPostingDetails.getSalaryMax());
        jobPosting.setClosingDate(jobPostingDetails.getClosingDate());
        jobPosting.setDepartment(jobPostingDetails.getDepartment());

        return jobPostingRepository.save(jobPosting);
    }

    public JobPosting closeJobPosting(Long id) {
        JobPosting jobPosting = getJobPostingById(id);
        jobPosting.setStatus("CLOSED");
        return jobPostingRepository.save(jobPosting);
    }

    public void deleteJobPosting(Long id) {
        jobPostingRepository.deleteById(id);
    }

    // Applicant methods
    public List<Applicant> getAllApplicants() {
        return applicantRepository.findAll();
    }

    public List<Applicant> getApplicantsByJobPosting(Long jobPostingId) {
        return applicantRepository.findByJobPostingId(jobPostingId);
    }

    public List<Applicant> getApplicantsByStatus(String status) {
        return applicantRepository.findByStatus(status);
    }

    public Applicant getApplicantById(Long id) {
        return applicantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Applicant not found"));
    }

    public Applicant submitApplication(Applicant applicant) {
        applicant.setStatus("APPLIED");
        return applicantRepository.save(applicant);
    }

    public Applicant updateApplicationStatus(Long id, String status, String notes, Integer rating) {
        Applicant applicant = getApplicantById(id);
        applicant.setStatus(status);
        if (notes != null) {
            applicant.setNotes(notes);
        }
        if (rating != null) {
            applicant.setRating(rating);
        }
        return applicantRepository.save(applicant);
    }

    public void deleteApplicant(Long id) {
        applicantRepository.deleteById(id);
    }
}
