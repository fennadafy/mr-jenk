package com.buy01.user_service.dto;

import com.buy01.user_service.model.User;

public record PublicUserResponse(String id, String name, String avatar) {
    public static PublicUserResponse mapToResponse(User u) {
        return new PublicUserResponse(u.getId(), u.getName(), u.getAvatar());
    }
}