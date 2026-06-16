package com.networkbanking.auth.repository;

import com.networkbanking.auth.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findTopByMobileAndUsedFalseOrderByExpiresAtDesc(String mobile);
}
