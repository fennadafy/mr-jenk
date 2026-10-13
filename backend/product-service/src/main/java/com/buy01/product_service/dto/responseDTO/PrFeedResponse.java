package com.buy01.product_service.dto.responseDTO;

import java.util.List;

public record PrFeedResponse<T>(
        List<T> products,
        int page,
        int size,
        boolean hasNext) {
}
