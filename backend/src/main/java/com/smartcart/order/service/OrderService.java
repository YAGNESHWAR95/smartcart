package com.smartcart.order.service;

import com.smartcart.cart.document.Cart;
import com.smartcart.cart.document.CartItem;
import com.smartcart.cart.service.CartService;
import com.smartcart.exception.BadRequestException;
import com.smartcart.exception.InsufficientStockException;
import com.smartcart.exception.ResourceNotFoundException;
import com.smartcart.exception.UnauthorizedAccessException;
import com.smartcart.order.document.Order;
import com.smartcart.order.document.OrderItem;
import com.smartcart.order.document.OrderStatus;
import com.smartcart.order.dto.CheckoutRequest;
import com.smartcart.order.dto.OrderDto;
import com.smartcart.order.dto.OrderItemDto;
import com.smartcart.order.repository.OrderRepository;
import com.smartcart.product.document.Product;
import com.smartcart.product.dto.PageResponse;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.user.document.User;
import com.smartcart.user.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Set<String> ALLOWED_DEMO_PAYMENT_METHODS = Set.of("COD", "DEMO_CARD", "DEMO_UPI");

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final MongoTemplate mongoTemplate;

    public OrderService(
            OrderRepository orderRepository,
            CartService cartService,
            ProductRepository productRepository,
            UserService userService,
            MongoTemplate mongoTemplate) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.productRepository = productRepository;
        this.userService = userService;
        this.mongoTemplate = mongoTemplate;
    }

    public OrderDto checkout(String userId, CheckoutRequest request) {
        String normalizedPayment = request.paymentMethod().trim().toUpperCase();
        if (!ALLOWED_DEMO_PAYMENT_METHODS.contains(normalizedPayment)) {
            throw new BadRequestException("Unsupported demo payment method. Allowed: COD, DEMO_CARD, DEMO_UPI.");
        }

        User user = userService.getByIdOrThrow(userId);
        Cart cart = cartService.getOrCreateCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty. Add items before checking out.");
        }

        List<String> productIds = cart.getItems().stream().map(CartItem::getProductId).toList();
        Map<String, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        for (CartItem cartItem : cart.getItems()) {
            Product product = productMap.get(cartItem.getProductId());
            if (product == null || !product.isActive()) {
                throw new BadRequestException("One or more items in your cart are no longer available.");
            }
            if (cartItem.getQuantity() <= 0) {
                throw new BadRequestException("Item quantity must be at least 1.");
            }
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for '" + product.getName() + "'. Available: " + product.getStockQuantity()
                );
            }
        }

        // Atomically reserve stock item-by-item, with compensating rollback if any item or save fails.
        List<CartItem> reservedItems = new ArrayList<>();
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        try {
            for (CartItem cartItem : cart.getItems()) {
                Product reserved = reserveStockAtomically(cartItem.getProductId(), cartItem.getQuantity());
                if (reserved == null) {
                    Product current = productMap.get(cartItem.getProductId());
                    String name = current != null ? current.getName() : cartItem.getProductId();
                    throw new InsufficientStockException("Insufficient stock for '" + name + "'. Please update your cart.");
                }
                reservedItems.add(cartItem);

                BigDecimal unitPrice = reserved.getPrice().setScale(2, RoundingMode.HALF_UP);
                BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                        .setScale(2, RoundingMode.HALF_UP);
                subtotal = subtotal.add(lineTotal);

                orderItems.add(new OrderItem(
                        reserved.getId(),
                        reserved.getName(),
                        unitPrice,
                        cartItem.getQuantity(),
                        lineTotal
                ));
            }

            subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
            BigDecimal shippingFee = CartService.calculateShippingFee(subtotal);
            BigDecimal total = subtotal.add(shippingFee).setScale(2, RoundingMode.HALF_UP);

            Order order = new Order();
            order.setOrderNumber(generateOrderNumber());
            order.setUserId(userId);
            order.setCustomerName(user.getFullName());
            order.setCustomerEmail(user.getEmail());
            order.setContactPhone(request.contactPhone().trim());
            order.setPaymentMethod(normalizedPayment);
            order.setShippingAddress(request.shippingAddress().trim());
            order.setItems(orderItems);
            order.setSubtotal(subtotal);
            order.setShippingFee(shippingFee);
            order.setTotal(total);
            order.setStatus(OrderStatus.PLACED);

            Order savedOrder = orderRepository.save(order);
            cartService.clearCart(userId);
            return toDto(savedOrder);
        } catch (RuntimeException ex) {
            restoreReservedStock(reservedItems);
            throw ex;
        }
    }

    public List<OrderDto> getMyOrders(String userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    public OrderDto getMyOrderById(String userId, String orderId) {
        Order order = getByIdOrThrow(orderId);
        if (!order.getUserId().equals(userId)) {
            throw new UnauthorizedAccessException("You cannot access another customer's order.");
        }
        return toDto(order);
    }

    public PageResponse<OrderDto> getAllOrdersAdmin(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));
        Page<Order> orderPage = orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(safePage, safeSize));
        List<OrderDto> content = orderPage.getContent().stream().map(this::toDto).toList();
        return new PageResponse<>(
                content,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.isLast()
        );
    }

    public OrderDto getOrderByIdAdmin(String orderId) {
        return toDto(getByIdOrThrow(orderId));
    }

    public OrderDto updateOrderStatus(String orderId, OrderStatus nextStatus) {
        Order order = getByIdOrThrow(orderId);
        if (order.getStatus() == nextStatus) {
            return toDto(order);
        }
        if (!order.getStatus().canTransitionTo(nextStatus)) {
            throw new BadRequestException(
                    "Invalid status transition from " + order.getStatus() + " to " + nextStatus + "."
            );
        }

        if (nextStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                incrementStock(item.getProductId(), item.getQuantity());
            }
        }

        order.setStatus(nextStatus);
        return toDto(orderRepository.save(order));
    }

    public Order getByIdOrThrow(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
    }

    private Product reserveStockAtomically(String productId, int quantity) {
        Query query = new Query(Criteria.where("id").is(productId)
                .and("active").is(true)
                .and("stockQuantity").gte(quantity));
        Update update = new Update().inc("stockQuantity", -quantity);
        return mongoTemplate.findAndModify(
                query,
                update,
                FindAndModifyOptions.options().returnNew(true),
                Product.class
        );
    }

    private void restoreReservedStock(List<CartItem> reservedItems) {
        for (CartItem item : reservedItems) {
            incrementStock(item.getProductId(), item.getQuantity());
        }
    }

    private void incrementStock(String productId, int quantity) {
        Query query = new Query(Criteria.where("id").is(productId));
        Update update = new Update().inc("stockQuantity", quantity);
        mongoTemplate.updateFirst(query, update, Product.class);
    }

    private String generateOrderNumber() {
        long timestampPart = System.currentTimeMillis() % 1_000_000L;
        int randomPart = ThreadLocalRandom.current().nextInt(100, 1000);
        return "ORD" + timestampPart + randomPart;
    }

    public OrderDto toDto(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(i -> new OrderItemDto(
                        i.getProductId(),
                        i.getProductName(),
                        i.getUnitPrice(),
                        i.getQuantity(),
                        i.getLineTotal()
                ))
                .toList();

        return new OrderDto(
                order.getId(),
                order.getOrderNumber(),
                order.getUserId(),
                order.getCustomerName(),
                order.getCustomerEmail(),
                order.getContactPhone(),
                order.getPaymentMethod(),
                itemDtos,
                order.getSubtotal(),
                order.getShippingFee(),
                order.getTotal(),
                order.getShippingAddress(),
                order.getStatus(),
                order.getStatus().allowedTransitions(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
