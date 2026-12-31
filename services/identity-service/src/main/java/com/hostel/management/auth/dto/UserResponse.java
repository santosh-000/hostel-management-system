package com.hostel.management.auth.dto;

import com.hostel.management.auth.UserAccount;

public record UserResponse(String id, String name, String email, String phone, String role) {
    public static UserResponse from(UserAccount user) {
        return new UserResponse(
                user.getId().toString(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name());
    }
}
