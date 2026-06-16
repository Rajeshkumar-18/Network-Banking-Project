package com.networkbanking.auth.service;

import com.networkbanking.auth.dto.*;
import com.networkbanking.auth.entity.OtpToken;
import com.networkbanking.auth.entity.User;
import com.networkbanking.auth.repository.OtpTokenRepository;
import com.networkbanking.auth.repository.UserRepository;
import com.networkbanking.auth.util.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OtpTokenRepository otpTokenRepository;
    private final JwtUtil jwtUtil;
    private final Random random = new Random();

    public AuthService(UserRepository userRepository, OtpTokenRepository otpTokenRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.otpTokenRepository = otpTokenRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (userRepository.existsByMobile(request.getMobile())) {
            throw new IllegalArgumentException("Mobile already registered");
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());
        user.setPasswordHash(hashPassword(request.getPassword()));

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail());

        return new AuthResponse(token, saved.getId(), saved.getFullName(), saved.getEmail(), saved.getMobile());
    }

    public AuthResponse login(LoginRequest request) {
        User user = findUserByEmailOrMobile(request.getEmailOrMobile())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!user.getPasswordHash().equals(hashPassword(request.getPassword()))) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getMobile());
    }

    @Transactional
    public AuthResponse sendOtp(OtpRequest request) {
        User user = userRepository.findByMobile(request.getMobile())
                .orElseThrow(() -> new IllegalArgumentException("Mobile number not registered"));

        String otp = String.format("%06d", random.nextInt(1000000));

        OtpToken token = new OtpToken();
        token.setMobile(request.getMobile());
        token.setOtpCode(otp);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otpTokenRepository.save(token);

        AuthResponse response = new AuthResponse();
        response.setMessage("OTP sent to mobile ending with " + request.getMobile().substring(6));
        response.setMobile(request.getMobile());
        // Demo: include OTP in response for development (remove in production)
        response.setToken("DEV_OTP:" + otp);
        return response;
    }

    @Transactional
    public AuthResponse verifyOtp(OtpVerifyRequest request) {
        User user = userRepository.findByMobile(request.getMobile())
                .orElseThrow(() -> new IllegalArgumentException("Mobile number not registered"));

        OtpToken otpToken = otpTokenRepository
                .findTopByMobileAndUsedFalseOrderByExpiresAtDesc(request.getMobile())
                .orElseThrow(() -> new IllegalArgumentException("No OTP found. Please request a new one."));

        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("OTP expired. Please request a new one.");
        }

        if (!otpToken.getOtpCode().equals(request.getOtp())) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getId(), user.getFullName(), user.getEmail(), user.getMobile());
    }

    private Optional<User> findUserByEmailOrMobile(String emailOrMobile) {
        if (emailOrMobile.contains("@")) {
            return userRepository.findByEmail(emailOrMobile);
        }
        return userRepository.findByMobile(emailOrMobile);
    }

    private String hashPassword(String password) {
        return Integer.toHexString(password.hashCode());
    }
}
