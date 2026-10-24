package com.buy01.user_service.dto;

import java.time.Instant;

import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;

public record AdminUserResponse(String id, String name, String email,
                                Role role,  Instant createdAt) {
    public static AdminUserResponse from(User u) {
        return new AdminUserResponse(u.getId(), u.getName(), u.getEmail(),
                u.getRole(), u.getCreatedAt());
    }
}