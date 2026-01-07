package com.hrms.hrm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Subscription;
import com.hrms.hrm.entity.SubscriptionPlan;
import com.hrms.hrm.enums.PlanType;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.SubscriptionPlanRepository;
import com.hrms.hrm.repository.SubscriptionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;

    public List<SubscriptionPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public List<SubscriptionPlan> getActivePlans() {
        return planRepository.findByActiveTrue();
    }

    public SubscriptionPlan createPlan(SubscriptionPlan plan) {
        return planRepository.save(plan);
    }

    public SubscriptionPlan getPlanByType(PlanType planType) {
        return planRepository.findByPlanType(planType)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));
    }

    public Subscription getSubscriptionByCompany(Long companyId) {
        return subscriptionRepository.findByCompanyId(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
    }

    public boolean hasModuleAccess(Long companyId, String moduleName) {
        Subscription subscription = getSubscriptionByCompany(companyId);
        SubscriptionPlan plan = subscription.getPlan();

        return switch (moduleName.toLowerCase()) {
            case "dashboard" -> plan.isDashboardAccess();
            case "attendance" -> plan.isAttendanceModule();
            case "leave" -> plan.isLeaveModule();
            case "payroll" -> plan.isPayrollModule();
            case "performance" -> plan.isPerformanceModule();
            case "asset" -> plan.isAssetModule();
            case "message" -> plan.isMessageModule();
            case "sales" -> plan.isSalesModule();
            case "location" -> plan.isLocationTrackerModule();
            case "recruitment" -> plan.isRecruitmentModule();
            default -> false;
        };
    }
}
