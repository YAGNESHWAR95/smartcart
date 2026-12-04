package com.smartcart.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        String id,
        List<CartItemResponse> items,
        int totalItems,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal total
) {
}
