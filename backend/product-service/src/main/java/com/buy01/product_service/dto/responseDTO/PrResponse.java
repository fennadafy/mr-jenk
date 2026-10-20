package com.buy01.product_service.dto.responseDTO;

import java.math.BigDecimal;
import java.util.List;

public record PrResponse(
                String id,
                String name,
                String description,
                BigDecimal price,
                Integer quantity,
                String ownerName,
                String ownerEmail,
                String ownerAvatar,
                String ownerId
// List<String> media
) {
}