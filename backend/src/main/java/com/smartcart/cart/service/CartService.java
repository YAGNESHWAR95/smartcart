package com.smartcart.cart.service;

import com.smartcart.cart.document.Cart;
import com.smartcart.cart.document.CartItem;
import com.smartcart.cart.dto.AddCartItemRequest;
import com.smartcart.cart.dto.CartItemResponse;
import com.smartcart.cart.dto.CartResponse;
import com.smartcart.cart.dto.UpdateCartItemRequest;
import com.smartcart.cart.repository.CartRepository;
import com.smartcart.exception.BadRequestException;
import com.smartcart.exception.InsufficientStockException;
import com.smartcart.exception.ResourceNotFoundException;
import com.smartcart.product.document.Product;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.product.service.ProductService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CartService {

    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("999.00");
    public static final BigDecimal STANDARD_SHIPPING_FEE = new BigDecimal("50.00");

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;

    public CartService(
            CartRepository cartRepository,
            ProductRepository productRepository,
            ProductService productService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.productService = productService;
    }

    public CartResponse getCart(String userId) {
        Cart cart = getOrCreateCart(userId);
        return buildCartResponse(cart);
    }

    public CartResponse addItem(String userId, AddCartItemRequest request) {
        Product product = productService.getByIdOrThrow(request.productId());
        if (!product.isActive()) {
            throw new BadRequestException("This product is currently unavailable.");
        }

        Cart cart = getOrCreateCart(userId);
        CartItem existing = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        int requestedQty = (existing != null ? existing.getQuantity() : 0) + request.quantity();
        if (requestedQty > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQuantity() + " unit(s) of '" + product.getName() + "' available in stock."
            );
        }

        if (existing != null) {
            existing.setQuantity(requestedQty);
        } else {
            cart.getItems().add(new CartItem(product.getId(), request.quantity()));
        }

        Cart saved = cartRepository.save(cart);
        return buildCartResponse(saved);
    }

    public CartResponse updateItemQuantity(String userId, String productId, UpdateCartItemRequest request) {
        Product product = productService.getByIdOrThrow(productId);
        if (!product.isActive()) {
            throw new BadRequestException("This product is currently unavailable.");
        }
        if (request.quantity() > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQuantity() + " unit(s) of '" + product.getName() + "' available in stock."
            );
        }

        Cart cart = getOrCreateCart(userId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProductId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product is not in your cart."));

        item.setQuantity(request.quantity());
        Cart saved = cartRepository.save(cart);
        return buildCartResponse(saved);
    }

    public CartResponse removeItem(String userId, String productId) {
        Cart cart = getOrCreateCart(userId);
        boolean removed = cart.getItems().removeIf(i -> i.getProductId().equals(productId));
        if (!removed) {
            throw new ResourceNotFoundException("Product is not in your cart.");
        }
        Cart saved = cartRepository.save(cart);
        return buildCartResponse(saved);
    }

    public void clearCart(String userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.save(cart);
        });
    }

    public Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(userId)));
    }

    public static BigDecimal calculateShippingFee(BigDecimal subtotal) {
        if (subtotal.compareTo(BigDecimal.ZERO) <= 0 || subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return STANDARD_SHIPPING_FEE;
    }

    private CartResponse buildCartResponse(Cart cart) {
        if (cart.getItems().isEmpty()) {
            BigDecimal zero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            return new CartResponse(cart.getId(), List.of(), 0, zero, zero, zero);
        }

        List<String> productIds = cart.getItems().stream()
                .map(CartItem::getProductId)
                .toList();
        Map<String, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : cart.getItems()) {
            Product product = productMap.get(item.getProductId());
            if (product == null) {
                continue;
            }
            BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            boolean available = product.isActive() && product.getStockQuantity() >= item.getQuantity();

            itemResponses.add(new CartItemResponse(
                    product.getId(),
                    product.getId(),
                    product.getName(),
                    product.getImageUrl(),
                    unitPrice,
                    product.getStockQuantity(),
                    item.getQuantity(),
                    lineTotal,
                    available
            ));

            subtotal = subtotal.add(lineTotal);
            totalItems += item.getQuantity();
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingFee = calculateShippingFee(subtotal);
        BigDecimal total = subtotal.add(shippingFee).setScale(2, RoundingMode.HALF_UP);

        return new CartResponse(cart.getId(), itemResponses, totalItems, subtotal, shippingFee, total);
    }
}
