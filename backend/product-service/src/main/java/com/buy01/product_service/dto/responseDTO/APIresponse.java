package com.buy01.product_service.dto.responseDTO;

public record APIresponse<T>(
        String message,
        T data) {
}