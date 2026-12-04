package com.smartcart.order;

import com.smartcart.cart.document.Cart;
import com.smartcart.cart.document.CartItem;
import com.smartcart.cart.dto.AddCartItemRequest;
import com.smartcart.cart.dto.CartResponse;
import com.smartcart.cart.repository.CartRepository;
import com.smartcart.cart.service.CartService;
import com.smartcart.category.service.CategoryService;
import com.smartcart.exception.BadRequestException;
import com.smartcart.exception.InsufficientStockException;
import com.smartcart.exception.UnauthorizedAccessException;
import com.smartcart.order.document.Order;
import com.smartcart.order.document.OrderStatus;
import com.smartcart.order.dto.CheckoutRequest;
import com.smartcart.order.dto.OrderDto;
import com.smartcart.order.repository.OrderRepository;
import com.smartcart.order.service.OrderService;
import com.smartcart.product.document.Product;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.product.service.ProductService;
import com.smartcart.user.document.Role;
import com.smartcart.user.document.User;
import com.smartcart.user.repository.UserRepository;
import com.smartcart.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartAndOrderServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryService categoryService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MongoTemplate mongoTemplate;

    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, categoryService, mongoTemplate);
        cartService = new CartService(cartRepository, productRepository, productService);
        UserService userService = new UserService(userRepository);
        orderService = new OrderService(orderRepository, cartService, productRepository, userService, mongoTemplate);
    }

    @Test
    void addItemRejectsQuantityExceedingStock() {
        Product product = new Product("Wireless Mouse", "Silent wireless mouse", new BigDecimal("799.00"), 3, "img", "cat1", false, true);
        product.setId("p1");
        when(productRepository.findById("p1")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(new Cart("u1")));

        assertThatThrownBy(() -> cartService.addItem("u1", new AddCartItemRequest("p1", 5)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Only 3 unit(s)");
    }

    @Test
    void cartCalculatesBackendSubtotalAndShippingFee() {
        Product p1 = new Product("Mouse", "Silent mouse", new BigDecimal("400.00"), 10, "img", "cat1", false, true);
        p1.setId("p1");
        Cart cart = new Cart("u1");
        cart.setId("c1");
        cart.getItems().add(new CartItem("p1", 2));

        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(productRepository.findAllById(List.of("p1"))).thenReturn(List.of(p1));

        CartResponse response = cartService.getCart("u1");

        assertThat(response.subtotal()).isEqualByComparingTo("800.00");
        assertThat(response.shippingFee()).isEqualByComparingTo("50.00");
        assertThat(response.total()).isEqualByComparingTo("850.00");
    }

    @Test
    void checkoutCreatesOrderWithSnapshotsAndClearsCart() {
        User user = new User("Customer", "cust@smartcart.com", "hash", Role.CUSTOMER);
        user.setId("u1");

        Product p1 = new Product("Headphones", "ANC headphones", new BigDecimal("1499.00"), 5, "img", "cat1", true, true);
        p1.setId("p1");

        Cart cart = new Cart("u1");
        cart.setId("c1");
        cart.getItems().add(new CartItem("p1", 2));

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId("u1")).thenReturn(Optional.of(cart));
        when(productRepository.findAllById(List.of("p1"))).thenReturn(List.of(p1));
        when(mongoTemplate.findAndModify(any(Query.class), any(Update.class), any(FindAndModifyOptions.class), eq(Product.class)))
                .thenReturn(p1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId("ord1");
            return o;
        });

        OrderDto order = orderService.checkout("u1", new CheckoutRequest("123 MG Road, Bengaluru, 560001", "9876543210", "COD"));

        assertThat(order.subtotal()).isEqualByComparingTo("2998.00");
        assertThat(order.shippingFee()).isEqualByComparingTo("0.00");
        assertThat(order.total()).isEqualByComparingTo("2998.00");
        assertThat(order.status()).isEqualTo(OrderStatus.PLACED);
        assertThat(order.items()).hasSize(1);
        assertThat(order.items().get(0).productName()).isEqualTo("Headphones");
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    void customerCannotViewAnotherCustomersOrder() {
        Order order = new Order();
        order.setId("ord1");
        order.setUserId("owner-user");
        when(orderRepository.findById("ord1")).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getMyOrderById("other-user", "ord1"))
                .isInstanceOf(UnauthorizedAccessException.class);
    }

    @Test
    void orderStatusRejectsInvalidTransitionAndAllowsValidTransition() {
        Order order = new Order();
        order.setId("ord1");
        order.setStatus(OrderStatus.PLACED);
        when(orderRepository.findById("ord1")).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> orderService.updateOrderStatus("ord1", OrderStatus.DELIVERED))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid status transition");

        OrderDto confirmed = orderService.updateOrderStatus("ord1", OrderStatus.CONFIRMED);
        assertThat(confirmed.status()).isEqualTo(OrderStatus.CONFIRMED);
    }
}
