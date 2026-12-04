package com.smartcart.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank(message = "Shipping address is required")
        @Size(min = 10, max = 500, message = "Shipping address must be between 10 and 500 characters")
        String shippingAddress,

        @NotBlank(message = "Contact phone is required")
        @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Please provide a valid contact phone number")
        String contactPhone,

        @NotBlank(message = "Payment method is required")
        String paymentMethod
) {
}
