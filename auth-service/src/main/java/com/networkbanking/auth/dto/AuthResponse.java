package com.networkbanking.auth.dto;

public class AuthResponse {

    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String mobile;
    private String message;

    public AuthResponse() {
    }

    public AuthResponse(String token, Long userId, String fullName, String email, String mobile) {
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.mobile = mobile;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
