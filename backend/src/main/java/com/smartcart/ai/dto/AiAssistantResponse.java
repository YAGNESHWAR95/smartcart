package com.smartcart.ai.dto;

import java.util.List;

public record AiAssistantResponse(
        String answer,
        List<String> referencedProductIds,
        List<AiProductSummary> products,
        boolean aiModelUsed
) {
}
