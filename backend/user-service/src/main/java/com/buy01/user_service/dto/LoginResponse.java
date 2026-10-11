package com.buy01.user_service.dto;

public record LoginResponse(String token,String tokenType, long expiresIn) {
}