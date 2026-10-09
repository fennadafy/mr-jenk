package com.buy01.user_service.dto;

import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;

public record UserResponse(String id, String name, String email, Role role, String avatar) {
        public static UserResponse mapToResponse(User user) {
                return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getAvatar());
        }
}