package com.hrms.hrm.controller;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.dto.response.ApiResponse;
import com.hrms.hrm.entity.Applicant;
import com.hrms.hrm.entity.JobPosting;
import com.hrms.hrm.entity.User;
import com.hrms.hrm.service.RecruitmentService;
import com.hrms.hrm.service.SubscriptionService;

import java.util.List;

@RestController
@RequestMapping("/api/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {

    private final RecruitmentService recruitmentService;
    private final SubscriptionService subscriptionService;

    private void checkAccess(Long companyId) {
        if (!subscriptionService.hasModuleAccess(companyId, "recruitment")) {
            throw new RuntimeException("Recruitment module not available in your subscription plan");
        }
    }

    // Job Posting Endpoints
    @GetMapping("/jobs")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<List<JobPosting>>> getAllJobPostings(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<JobPosting> jobs = recruitmentService.getJobPostingsByCompany(user.getCompany().getId());
        return ResponseEntity.ok(ApiResponse.success("Job postings retrieved successfully", jobs));
    }

    @GetMapping("/jobs/open")
    public ResponseEntity<ApiResponse<List<JobPosting>>> getOpenJobPostings(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<JobPosting> jobs = recruitmentService.getOpenJobPostings();
        return ResponseEntity.ok(ApiResponse.success("Open job postings retrieved successfully", jobs));
    }

    @GetMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<JobPosting>> getJobPostingById(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        JobPosting job = recruitmentService.getJobPostingById(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting retrieved successfully", job));
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<JobPosting>> createJobPosting(
            @RequestBody JobPosting jobPosting,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        jobPosting.setCompany(user.getCompany());
        JobPosting created = recruitmentService.createJobPosting(jobPosting);
        return ResponseEntity.ok(ApiResponse.success("Job posting created successfully", created));
    }

    @PutMapping("/jobs/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<JobPosting>> updateJobPosting(
            @PathVariable Long id,
            @RequestBody JobPosting jobPosting,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        JobPosting updated = recruitmentService.updateJobPosting(id, jobPosting);
        return ResponseEntity.ok(ApiResponse.success("Job posting updated successfully", updated));
    }

    @PutMapping("/jobs/{id}/close")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<JobPosting>> closeJobPosting(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        JobPosting closed = recruitmentService.closeJobPosting(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting closed successfully", closed));
    }

    @DeleteMapping("/jobs/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteJobPosting(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        recruitmentService.deleteJobPosting(id);
        return ResponseEntity.ok(ApiResponse.success("Job posting deleted successfully", null));
    }

    // Applicant Endpoints
    @GetMapping("/applicants")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<List<Applicant>>> getAllApplicants(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Applicant> applicants = recruitmentService.getAllApplicants();
        return ResponseEntity.ok(ApiResponse.success("Applicants retrieved successfully", applicants));
    }

    @GetMapping("/jobs/{jobId}/applicants")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<List<Applicant>>> getApplicantsByJob(
            @PathVariable Long jobId,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        List<Applicant> applicants = recruitmentService.getApplicantsByJobPosting(jobId);
        return ResponseEntity.ok(ApiResponse.success("Applicants retrieved successfully", applicants));
    }

    @GetMapping("/applicants/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Applicant>> getApplicantById(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Applicant applicant = recruitmentService.getApplicantById(id);
        return ResponseEntity.ok(ApiResponse.success("Applicant retrieved successfully", applicant));
    }

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<Applicant>> submitApplication(@RequestBody Applicant applicant) {
        Applicant submitted = recruitmentService.submitApplication(applicant);
        return ResponseEntity.ok(ApiResponse.success("Application submitted successfully", submitted));
    }

    @PutMapping("/applicants/{id}/status")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Applicant>> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) Integer rating,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        Applicant updated = recruitmentService.updateApplicationStatus(id, status, notes, rating);
        return ResponseEntity.ok(ApiResponse.success("Application status updated successfully", updated));
    }

    @DeleteMapping("/applicants/{id}")
    @PreAuthorize("hasAnyRole('COMPANY_ADMIN', 'HR_MANAGER')")
    public ResponseEntity<ApiResponse<Void>> deleteApplicant(
            @PathVariable Long id,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        checkAccess(user.getCompany().getId());

        recruitmentService.deleteApplicant(id);
        return ResponseEntity.ok(ApiResponse.success("Applicant deleted successfully", null));
    }
}
