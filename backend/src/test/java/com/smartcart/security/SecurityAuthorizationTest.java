package com.smartcart.security;

import com.smartcart.admin.controller.AdminController;
import com.smartcart.admin.dto.DashboardStatsDto;
import com.smartcart.admin.service.AdminService;
import com.smartcart.category.service.CategoryService;
import com.smartcart.order.service.OrderService;
import com.smartcart.product.controller.ProductController;
import com.smartcart.product.dto.PageResponse;
import com.smartcart.product.service.ProductService;
import com.smartcart.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {ProductController.class, AdminController.class})
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;
    @MockitoBean
    private ProductService productService;
    @MockitoBean
    private AdminService adminService;
    @MockitoBean
    private CategoryService categoryService;
    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private UserService userService;

    @Test
    void publicProductsEndpointAllowsAnonymousAccess() throws Exception {
        when(productService.searchActiveProducts(null, null, null, null, "newest", 0, 12))
                .thenReturn(new PageResponse<>(List.of(), 0, 12, 0, 0, true));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void adminDashboardRejectsAnonymousWith401() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void adminDashboardRejectsCustomerWith403() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminDashboardAllowsAdminWith200() throws Exception {
        when(adminService.getDashboardStats()).thenReturn(
                new DashboardStatsDto(5, 5, 0, 2, 10, 4, new BigDecimal("5000.00"), List.of())
        );

        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isOk());
    }
}
