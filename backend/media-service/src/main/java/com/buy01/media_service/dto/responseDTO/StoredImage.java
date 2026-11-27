package com.buy01.media_service.dto.responseDTO;

public record StoredImage(
        byte[] bytes,
        String contentType
) {}