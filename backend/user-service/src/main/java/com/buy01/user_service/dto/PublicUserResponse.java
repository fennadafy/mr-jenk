package com.buy01.user_service.dto;

import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;

public record PublicUserResponse(String id, String name, String avatar, Role role) {
    public static PublicUserResponse mapToResponse(User u) {
        System.out.println("USER DATA================> " + u);
        return new PublicUserResponse(u.getId(), u.getName(), u.getAvatar(), u.getRole());
    }
}