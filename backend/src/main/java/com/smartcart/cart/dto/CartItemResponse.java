package com.smartcart.cart.dto;

import java.math.BigDecimal;

public record CartItemResponse(
        String id,
        String productId,
        String productName,
        String imageUrl,
        BigDecimal unitPrice,
        int stockQuantity,
        int quantity,
        BigDecimal lineTotal,
        boolean available
) {
}
