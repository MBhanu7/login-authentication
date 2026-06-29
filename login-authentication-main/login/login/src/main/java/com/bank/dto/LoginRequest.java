package com.bank.dto;

public class LoginRequest {
    private Long customerId;
    private String password;

    // Default constructor (required for JSON deserialization)
    public LoginRequest() {}

    // Getters and setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
