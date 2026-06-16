package com.networkbanking.mutualfund.config;

import com.networkbanking.mutualfund.entity.InvestmentPlan;
import com.networkbanking.mutualfund.entity.UserInvestment;
import com.networkbanking.mutualfund.repository.InvestmentPlanRepository;
import com.networkbanking.mutualfund.repository.UserInvestmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initMutualFunds(InvestmentPlanRepository planRepo,
                                      UserInvestmentRepository investmentRepo) {
        return args -> {
            if (planRepo.count() > 0) return;

            InvestmentPlan equity = new InvestmentPlan();
            equity.setPlanName("NB Growth Equity Fund");
            equity.setCategory("EQUITY");
            equity.setMinInvestment(new BigDecimal("5000"));
            equity.setExpectedReturn(new BigDecimal("12.5"));
            equity.setRiskLevel("HIGH");
            equity.setDescription("Long-term equity fund focused on large-cap growth stocks.");
            equity = planRepo.save(equity);

            InvestmentPlan debt = new InvestmentPlan();
            debt.setPlanName("NB Stable Debt Fund");
            debt.setCategory("DEBT");
            debt.setMinInvestment(new BigDecimal("1000"));
            debt.setExpectedReturn(new BigDecimal("7.2"));
            debt.setRiskLevel("LOW");
            debt.setDescription("Conservative debt fund for stable returns.");
            debt = planRepo.save(debt);

            InvestmentPlan hybrid = new InvestmentPlan();
            hybrid.setPlanName("NB Balanced Hybrid Fund");
            hybrid.setCategory("HYBRID");
            hybrid.setMinInvestment(new BigDecimal("3000"));
            hybrid.setExpectedReturn(new BigDecimal("9.8"));
            hybrid.setRiskLevel("MEDIUM");
            hybrid.setDescription("Balanced mix of equity and debt instruments.");
            hybrid = planRepo.save(hybrid);

            UserInvestment inv1 = new UserInvestment();
            inv1.setUserId(1L);
            inv1.setPlanId(equity.getId());
            inv1.setPlanName(equity.getPlanName());
            inv1.setInvestedAmount(new BigDecimal("50000"));
            inv1.setCurrentValue(new BigDecimal("58200"));
            inv1.setInvestmentDate(LocalDate.of(2024, 3, 15));
            investmentRepo.save(inv1);

            UserInvestment inv2 = new UserInvestment();
            inv2.setUserId(1L);
            inv2.setPlanId(debt.getId());
            inv2.setPlanName(debt.getPlanName());
            inv2.setInvestedAmount(new BigDecimal("25000"));
            inv2.setCurrentValue(new BigDecimal("27100"));
            inv2.setInvestmentDate(LocalDate.of(2024, 8, 1));
            investmentRepo.save(inv2);
        };
    }
}
