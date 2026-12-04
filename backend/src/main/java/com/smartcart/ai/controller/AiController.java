package com.smartcart.ai.controller;

import com.smartcart.ai.dto.AiAssistantRequest;
import com.smartcart.ai.dto.AiAssistantResponse;
import com.smartcart.ai.service.AiAssistantService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAssistantService aiAssistantService;

    public AiController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/assistant")
    public ResponseEntity<AiAssistantResponse> askAssistant(
            @Valid @RequestBody AiAssistantRequest request,
            HttpServletRequest httpRequest) {
        String clientKey = httpRequest.getRemoteAddr() != null ? httpRequest.getRemoteAddr() : "anonymous";
        return ResponseEntity.ok(aiAssistantService.askAssistant(request, clientKey));
    }
}
