package com.smartcart.ai.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StorePolicyService {

    private static final List<String> POLICY_SECTIONS = List.of(
            "Shipping Policy: Free shipping on orders of Rs. 999.00 or above. Orders below Rs. 999.00 carry a flat Rs. 50.00 standard shipping fee. Estimated delivery is 3 to 5 business days across serviceable locations.",
            "Return & Refund Policy: Customers can request a return within 7 days of delivery for unused products in original packaging with all accessories. Refunds are processed within 5 to 7 business days after quality verification.",
            "Warranty Policy: Electronics, Audio & Wearables, and Laptops & Accessories include standard 1-year manufacturer warranty unless stated otherwise on the product description.",
            "Payment Policy: SmartCart currently supports Cash on Delivery (COD), Demo Card, and Demo UPI options at checkout. Never share passwords, OTPs, or real card details.",
            "Order Cancellation Policy: Orders can be cancelled while in PLACED, CONFIRMED, or PROCESSING status before shipment. Once SHIPPED or DELIVERED, cancellation is not available."
    );

    public String getAllPoliciesText() {
        return String.join("\n", POLICY_SECTIONS);
    }

    public boolean isPolicyRelatedQuery(String message) {
        String lower = message.toLowerCase();
        return lower.contains("return")
                || lower.contains("refund")
                || lower.contains("shipping")
                || lower.contains("delivery")
                || lower.contains("warranty")
                || lower.contains("cancel")
                || lower.contains("payment")
                || lower.contains("policy")
                || lower.contains("policies");
    }

    public String getRelevantPoliciesText(String message) {
        String lower = message.toLowerCase();
        List<String> matched = POLICY_SECTIONS.stream()
                .filter(p -> {
                    String pLower = p.toLowerCase();
                    if (lower.contains("return") || lower.contains("refund")) {
                        return pLower.contains("return");
                    }
                    if (lower.contains("shipping") || lower.contains("delivery")) {
                        return pLower.contains("shipping");
                    }
                    if (lower.contains("warranty")) {
                        return pLower.contains("warranty");
                    }
                    if (lower.contains("cancel")) {
                        return pLower.contains("cancellation");
                    }
                    if (lower.contains("payment")) {
                        return pLower.contains("payment");
                    }
                    return true;
                })
                .toList();

        return matched.isEmpty() ? getAllPoliciesText() : String.join("\n", matched);
    }
}
