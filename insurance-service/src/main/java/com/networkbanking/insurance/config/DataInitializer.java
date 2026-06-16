package com.networkbanking.insurance.config;

import com.networkbanking.insurance.entity.InsurancePolicy;
import com.networkbanking.insurance.repository.InsurancePolicyRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initInsurance(InsurancePolicyRepository policyRepository) {
        return args -> {
            if (policyRepository.count() > 0) return;

            InsurancePolicy health = new InsurancePolicy();
            health.setUserId(1L);
            health.setPolicyType("HEALTH");
            health.setPolicyNumber("HLT-NB-2024-001");
            health.setPolicyName("NB Family Health Shield");
            health.setCoverageAmount(new BigDecimal("500000"));
            health.setPremiumAmount(new BigDecimal("12000"));
            health.setPremiumFrequency("YEARLY");
            health.setStartDate(LocalDate.of(2024, 1, 1));
            health.setEndDate(LocalDate.of(2025, 12, 31));
            policyRepository.save(health);

            InsurancePolicy term = new InsurancePolicy();
            term.setUserId(1L);
            term.setPolicyType("TERM");
            term.setPolicyNumber("TRM-NB-2023-045");
            term.setPolicyName("NB Life Secure Term Plan");
            term.setCoverageAmount(new BigDecimal("10000000"));
            term.setPremiumAmount(new BigDecimal("18000"));
            term.setPremiumFrequency("YEARLY");
            term.setStartDate(LocalDate.of(2023, 6, 1));
            term.setEndDate(LocalDate.of(2043, 5, 31));
            policyRepository.save(term);
        };
    }
}
