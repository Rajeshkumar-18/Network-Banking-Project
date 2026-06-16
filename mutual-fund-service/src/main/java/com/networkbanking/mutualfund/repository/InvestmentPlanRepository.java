package com.networkbanking.mutualfund.repository;

import com.networkbanking.mutualfund.entity.InvestmentPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestmentPlanRepository extends JpaRepository<InvestmentPlan, Long> {
    List<InvestmentPlan> findByCategory(String category);
}
