package com.buy01.user_service.dto;

public record MediaResponse(
        String message,
        AvatarResponse data
) {
    public record AvatarResponse(String id, String url) {}
}