package com.buy01.product_service.dto.responseDTO;

public record OwnerData(
        String id,
        String name,
        String email,
        String role,
        String avatar) {
}