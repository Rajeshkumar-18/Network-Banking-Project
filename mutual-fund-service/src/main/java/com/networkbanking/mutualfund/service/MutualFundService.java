package com.networkbanking.mutualfund.service;

import com.networkbanking.mutualfund.dto.InvestmentApplyRequest;
import com.networkbanking.mutualfund.entity.InvestmentPlan;
import com.networkbanking.mutualfund.entity.UserInvestment;
import com.networkbanking.mutualfund.repository.InvestmentPlanRepository;
import com.networkbanking.mutualfund.repository.UserInvestmentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MutualFundService {

    private final InvestmentPlanRepository planRepository;
    private final UserInvestmentRepository investmentRepository;

    public MutualFundService(InvestmentPlanRepository planRepository,
                             UserInvestmentRepository investmentRepository) {
        this.planRepository = planRepository;
        this.investmentRepository = investmentRepository;
    }

    public List<InvestmentPlan> getAllPlans() {
        return planRepository.findAll();
    }

    public InvestmentPlan getPlanDetails(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
    }

    public List<UserInvestment> getUserInvestments(Long userId) {
        return investmentRepository.findByUserId(userId);
    }

    public UserInvestment applyForInvestment(InvestmentApplyRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (request.getPlanId() == null) {
            throw new IllegalArgumentException("Investment plan is required");
        }
        if (request.getInvestedAmount() == null) {
            throw new IllegalArgumentException("Investment amount is required");
        }

        InvestmentPlan plan = planRepository.findById(request.getPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Investment plan not found"));

        if (request.getInvestedAmount().compareTo(plan.getMinInvestment()) < 0) {
            throw new IllegalArgumentException(
                    "Minimum investment for this plan is " + plan.getMinInvestment());
        }

        UserInvestment investment = new UserInvestment();
        investment.setUserId(request.getUserId());
        investment.setPlanId(plan.getId());
        investment.setPlanName(plan.getPlanName());
        investment.setInvestedAmount(request.getInvestedAmount());
        investment.setCurrentValue(request.getInvestedAmount());
        investment.setInvestmentDate(LocalDate.now());
        investment.setStatus("ACTIVE");
        return investmentRepository.save(investment);
    }
}
