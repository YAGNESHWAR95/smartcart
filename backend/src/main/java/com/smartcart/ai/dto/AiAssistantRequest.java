package com.smartcart.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AiAssistantRequest(
        @NotBlank(message = "Please enter a question for SmartCart AI.")
        @Size(max = 500, message = "Message must not exceed 500 characters.")
        String message
) {
}
