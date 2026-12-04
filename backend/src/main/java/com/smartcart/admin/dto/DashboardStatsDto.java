package com.smartcart.admin.dto;

import com.smartcart.order.dto.OrderDto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardStatsDto(
        long totalProducts,
        long activeProducts,
        long lowStockProducts,
        long totalCategories,
        long totalCustomers,
        long totalOrders,
        BigDecimal totalSales,
        List<OrderDto> recentOrders
) {
}
