package com.smartcart.order.dto;

import com.smartcart.order.document.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public record OrderDto(
        String id,
        String orderNumber,
        String userId,
        String customerName,
        String customerEmail,
        String contactPhone,
        String paymentMethod,
        List<OrderItemDto> items,
        BigDecimal subtotal,
        BigDecimal shippingFee,
        BigDecimal total,
        String shippingAddress,
        OrderStatus status,
        Set<OrderStatus> allowedNextStatuses,
        Instant createdAt,
        Instant updatedAt
) {
}
