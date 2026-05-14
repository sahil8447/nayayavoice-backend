package com.nyayavoice.nyayavoice.model;

public class AuthResponse {
    private String userId;
    private String message;

    public AuthResponse(String userId, String message) {
        this.userId = userId;
        this.message = message;
    }

    public String getUserId() { return userId; }
    public String getMessage() { return message; }
}