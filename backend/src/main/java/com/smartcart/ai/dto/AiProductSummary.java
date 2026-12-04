package com.smartcart.ai.dto;

import java.math.BigDecimal;

public record AiProductSummary(
        String id,
        String name,
        String categoryName,
        BigDecimal price,
        int stockQuantity,
        String imageUrl
) {
}
