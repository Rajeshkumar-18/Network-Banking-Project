package com.networkbanking.insurance.service;

import com.networkbanking.insurance.dto.InsuranceApplyRequest;
import com.networkbanking.insurance.entity.InsurancePolicy;
import com.networkbanking.insurance.repository.InsurancePolicyRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class InsuranceService {

    private static final Set<String> VALID_POLICY_TYPES = new HashSet<String>(
            Arrays.asList("HEALTH", "TERM"));
    private static final Set<String> VALID_FREQUENCIES = new HashSet<String>(
            Arrays.asList("MONTHLY", "QUARTERLY", "YEARLY"));

    private final InsurancePolicyRepository policyRepository;

    public InsuranceService(InsurancePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    public List<InsurancePolicy> getAllPolicies(Long userId) {
        return policyRepository.findByUserId(userId);
    }

    public InsurancePolicy applyForPolicy(InsuranceApplyRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (request.getPolicyType() == null || request.getPolicyType().trim().isEmpty()) {
            throw new IllegalArgumentException("Policy type is required");
        }
        if (request.getPolicyName() == null || request.getPolicyName().trim().isEmpty()) {
            throw new IllegalArgumentException("Policy name is required");
        }
        if (request.getCoverageAmount() == null
                || request.getCoverageAmount().compareTo(BigDecimal.valueOf(100000)) < 0) {
            throw new IllegalArgumentException("Coverage amount must be at least 1,00,000");
        }
        if (request.getPremiumFrequency() == null || request.getPremiumFrequency().trim().isEmpty()) {
            throw new IllegalArgumentException("Premium frequency is required");
        }

        String policyType = request.getPolicyType().trim().toUpperCase();
        if (!VALID_POLICY_TYPES.contains(policyType)) {
            throw new IllegalArgumentException("Invalid policy type. Choose HEALTH or TERM");
        }

        String frequency = request.getPremiumFrequency().trim().toUpperCase();
        if (!VALID_FREQUENCIES.contains(frequency)) {
            throw new IllegalArgumentException("Invalid premium frequency. Choose MONTHLY, QUARTERLY, or YEARLY");
        }

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = "TERM".equals(policyType)
                ? startDate.plusYears(20)
                : startDate.plusYears(1);

        InsurancePolicy policy = new InsurancePolicy();
        policy.setUserId(request.getUserId());
        policy.setPolicyType(policyType);
        policy.setPolicyName(request.getPolicyName().trim());
        policy.setPolicyNumber(generatePolicyNumber(policyType));
        policy.setCoverageAmount(request.getCoverageAmount());
        policy.setPremiumAmount(calculatePremium(request.getCoverageAmount(), policyType, frequency));
        policy.setPremiumFrequency(frequency);
        policy.setStartDate(startDate);
        policy.setEndDate(endDate);
        policy.setStatus("ACTIVE");
        return policyRepository.save(policy);
    }

    private String generatePolicyNumber(String policyType) {
        String prefix = "HEALTH".equals(policyType) ? "HLT" : "TRM";
        int suffix = ThreadLocalRandom.current().nextInt(100, 999);
        return prefix + "-NB-" + LocalDate.now().getYear() + "-" + suffix;
    }

    private BigDecimal calculatePremium(BigDecimal coverage, String policyType, String frequency) {
        BigDecimal yearlyRate = "HEALTH".equals(policyType)
                ? new BigDecimal("0.024")
                : new BigDecimal("0.0018");
        BigDecimal yearlyPremium = coverage.multiply(yearlyRate).setScale(2, RoundingMode.HALF_UP);

        if ("MONTHLY".equals(frequency)) {
            return yearlyPremium.divide(new BigDecimal("12"), 2, RoundingMode.HALF_UP);
        }
        if ("QUARTERLY".equals(frequency)) {
            return yearlyPremium.divide(new BigDecimal("4"), 2, RoundingMode.HALF_UP);
        }
        return yearlyPremium;
    }

    public List<InsurancePolicy> getPoliciesByType(Long userId, String policyType) {
        return policyRepository.findByUserIdAndPolicyType(userId, policyType.toUpperCase());
    }

    public InsurancePolicy getPolicyDetails(Long policyId) {
        return policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalArgumentException("Policy not found"));
    }
}
