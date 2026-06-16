package com.networkbanking.mutualfund.repository;

import com.networkbanking.mutualfund.entity.UserInvestment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserInvestmentRepository extends JpaRepository<UserInvestment, Long> {
    List<UserInvestment> findByUserId(Long userId);
}
