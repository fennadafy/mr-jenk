package com.buy01.media_service.dto.responseDTO;

public record APIResponse<T>(
        String message,
        T data) {
}