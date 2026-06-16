package com.networkbanking.insurance.repository;

import com.networkbanking.insurance.entity.InsurancePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InsurancePolicyRepository extends JpaRepository<InsurancePolicy, Long> {
    List<InsurancePolicy> findByUserId(Long userId);
    List<InsurancePolicy> findByUserIdAndPolicyType(Long userId, String policyType);
}
