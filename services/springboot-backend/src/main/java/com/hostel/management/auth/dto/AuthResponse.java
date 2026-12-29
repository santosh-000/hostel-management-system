package com.hostel.management.auth.dto;

public record AuthResponse(boolean success, String message, UserResponse user, String accessToken) {}
