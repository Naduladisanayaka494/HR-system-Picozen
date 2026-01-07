package com.hrms.hrm.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.PerformanceAppraisal;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.PerformanceAppraisalRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PerformanceService {

    private final PerformanceAppraisalRepository appraisalRepository;

    public List<PerformanceAppraisal> getAllAppraisals() {
        return appraisalRepository.findAll();
    }

    public List<PerformanceAppraisal> getAppraisalsByEmployee(Long employeeId) {
        return appraisalRepository.findByEmployeeId(employeeId);
    }

    public PerformanceAppraisal getAppraisalById(Long id) {
        return appraisalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appraisal not found"));
    }

    public PerformanceAppraisal createAppraisal(PerformanceAppraisal appraisal) {
        // Calculate overall rating
        double totalRating = 0;
        int ratingCount = 0;

        if (appraisal.getTechnicalSkillsRating() != null) {
            totalRating += appraisal.getTechnicalSkillsRating();
            ratingCount++;
        }
        if (appraisal.getCommunicationRating() != null) {
            totalRating += appraisal.getCommunicationRating();
            ratingCount++;
        }
        if (appraisal.getTeamworkRating() != null) {
            totalRating += appraisal.getTeamworkRating();
            ratingCount++;
        }
        if (appraisal.getProductivityRating() != null) {
            totalRating += appraisal.getProductivityRating();
            ratingCount++;
        }
        if (appraisal.getLeadershipRating() != null) {
            totalRating += appraisal.getLeadershipRating();
            ratingCount++;
        }

        if (ratingCount > 0) {
            appraisal.setOverallRating(totalRating / ratingCount);
        }

        return appraisalRepository.save(appraisal);
    }

    public PerformanceAppraisal updateAppraisal(Long id, PerformanceAppraisal appraisalDetails) {
        PerformanceAppraisal appraisal = getAppraisalById(id);

        appraisal.setTechnicalSkillsRating(appraisalDetails.getTechnicalSkillsRating());
        appraisal.setCommunicationRating(appraisalDetails.getCommunicationRating());
        appraisal.setTeamworkRating(appraisalDetails.getTeamworkRating());
        appraisal.setProductivityRating(appraisalDetails.getProductivityRating());
        appraisal.setLeadershipRating(appraisalDetails.getLeadershipRating());
        appraisal.setStrengths(appraisalDetails.getStrengths());
        appraisal.setAreasOfImprovement(appraisalDetails.getAreasOfImprovement());
        appraisal.setGoals(appraisalDetails.getGoals());
        appraisal.setComments(appraisalDetails.getComments());

        // Recalculate overall rating
        double totalRating = 0;
        int ratingCount = 0;

        if (appraisal.getTechnicalSkillsRating() != null) {
            totalRating += appraisal.getTechnicalSkillsRating();
            ratingCount++;
        }
        if (appraisal.getCommunicationRating() != null) {
            totalRating += appraisal.getCommunicationRating();
            ratingCount++;
        }
        if (appraisal.getTeamworkRating() != null) {
            totalRating += appraisal.getTeamworkRating();
            ratingCount++;
        }
        if (appraisal.getProductivityRating() != null) {
            totalRating += appraisal.getProductivityRating();
            ratingCount++;
        }
        if (appraisal.getLeadershipRating() != null) {
            totalRating += appraisal.getLeadershipRating();
            ratingCount++;
        }

        if (ratingCount > 0) {
            appraisal.setOverallRating(totalRating / ratingCount);
        }

        return appraisalRepository.save(appraisal);
    }

    public void deleteAppraisal(Long id) {
        appraisalRepository.deleteById(id);
    }
}