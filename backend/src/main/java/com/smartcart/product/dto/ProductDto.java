package com.smartcart.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductDto(
        String id,
        String name,
        String description,
        BigDecimal price,
        int stockQuantity,
        String imageUrl,
        String categoryId,
        String categoryName,
        boolean featured,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
