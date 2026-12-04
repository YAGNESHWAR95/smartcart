package com.smartcart.admin.service;

import com.smartcart.admin.dto.DashboardStatsDto;
import com.smartcart.category.repository.CategoryRepository;
import com.smartcart.order.document.Order;
import com.smartcart.order.document.OrderStatus;
import com.smartcart.order.dto.OrderDto;
import com.smartcart.order.repository.OrderRepository;
import com.smartcart.order.service.OrderService;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.user.document.Role;
import com.smartcart.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class AdminService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public AdminService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            OrderService orderService) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    public DashboardStatsDto getDashboardStats() {
        long totalProducts = productRepository.count();
        long activeProducts = productRepository.countByActiveTrue();
        long lowStockProducts = productRepository.countByStockQuantityLessThanEqual(5);
        long totalCategories = categoryRepository.count();
        long totalCustomers = userRepository.countByRole(Role.CUSTOMER);
        long totalOrders = orderRepository.count();

        BigDecimal totalSales = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED && o.getTotal() != null)
                .map(Order::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        List<OrderDto> recentOrders = orderRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(orderService::toDto)
                .toList();

        return new DashboardStatsDto(
                totalProducts,
                activeProducts,
                lowStockProducts,
                totalCategories,
                totalCustomers,
                totalOrders,
                totalSales,
                recentOrders
        );
    }
}
