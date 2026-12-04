package com.smartcart.admin.controller;

import com.smartcart.admin.dto.DashboardStatsDto;
import com.smartcart.admin.service.AdminService;
import com.smartcart.category.dto.CategoryDto;
import com.smartcart.category.dto.CategoryRequest;
import com.smartcart.category.service.CategoryService;
import com.smartcart.order.dto.OrderDto;
import com.smartcart.order.dto.OrderStatusUpdateRequest;
import com.smartcart.order.service.OrderService;
import com.smartcart.product.dto.PageResponse;
import com.smartcart.product.dto.ProductDto;
import com.smartcart.product.dto.ProductRequest;
import com.smartcart.product.dto.StockUpdateRequest;
import com.smartcart.product.service.ProductService;
import com.smartcart.user.dto.UserDto;
import com.smartcart.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;

    public AdminController(
            AdminService adminService,
            ProductService productService,
            CategoryService categoryService,
            OrderService orderService,
            UserService userService) {
        this.adminService = adminService;
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardStatsDto> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<UserDto>> getCustomers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    // --- Category Management ---

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(request));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable String id,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(id, request));
    }

    @PatchMapping("/categories/{id}/status")
    public ResponseEntity<CategoryDto> setCategoryStatus(
            @PathVariable String id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(categoryService.setCategoryActive(id, active));
    }

    // --- Product & Inventory Management ---

    @GetMapping("/products")
    public ResponseEntity<PageResponse<ProductDto>> getAllProducts(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(
                productService.searchAllProductsAdmin(query, categoryId, active, sort, page, size)
        );
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable String id) {
        return ResponseEntity.ok(productService.getAdminProductById(id));
    }

    @PostMapping("/products")
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(request));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @PatchMapping("/products/{id}/stock")
    public ResponseEntity<ProductDto> updateStock(
            @PathVariable String id,
            @Valid @RequestBody StockUpdateRequest request) {
        return ResponseEntity.ok(productService.updateStock(id, request.stockQuantity()));
    }

    @PatchMapping("/products/{id}/status")
    public ResponseEntity<ProductDto> setProductStatus(
            @PathVariable String id,
            @RequestParam boolean active) {
        return ResponseEntity.ok(productService.setProductActive(id, active));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<ProductDto> deactivateProduct(@PathVariable String id) {
        return ResponseEntity.ok(productService.setProductActive(id, false));
    }

    // --- Order Management ---

    @GetMapping("/orders")
    public ResponseEntity<PageResponse<OrderDto>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(orderService.getAllOrdersAdmin(page, size));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable String id) {
        return ResponseEntity.ok(orderService.getOrderByIdAdmin(id));
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(
            @PathVariable String id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.status()));
    }
}
