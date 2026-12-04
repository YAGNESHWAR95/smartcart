package com.smartcart.ai;

import com.smartcart.ai.dto.AiAssistantRequest;
import com.smartcart.ai.dto.AiAssistantResponse;
import com.smartcart.ai.service.AiAssistantService;
import com.smartcart.ai.service.AiRateLimiter;
import com.smartcart.ai.service.ProductRetrievalService;
import com.smartcart.ai.service.StorePolicyService;
import com.smartcart.category.service.CategoryService;
import com.smartcart.exception.RateLimitExceededException;
import com.smartcart.product.document.Product;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.product.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiAssistantServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryService categoryService;
    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private ObjectProvider<ChatClient.Builder> chatClientBuilderProvider;

    private AiAssistantService aiAssistantService;

    @BeforeEach
    void setUp() {
        ProductService productService = new ProductService(productRepository, categoryService, mongoTemplate);
        ProductRetrievalService retrievalService = new ProductRetrievalService(productRepository, categoryService, productService);
        StorePolicyService policyService = new StorePolicyService();
        AiRateLimiter rateLimiter = new AiRateLimiter(3);
        when(chatClientBuilderProvider.getIfAvailable()).thenReturn(null);
        aiAssistantService = new AiAssistantService(
                retrievalService,
                policyService,
                rateLimiter,
                chatClientBuilderProvider,
                "not-configured"
        );
    }

    @Test
    void recommendsBudgetMatchingProductsFromMongoDb() {
        Product bagUnder2000 = new Product(
                "UrbanShield 15.6-inch Laptop Bag",
                "Water-resistant commuter laptop bag.",
                new BigDecimal("1699.00"),
                20,
                "img1",
                "cat-bags",
                true,
                true
        );
        bagUnder2000.setId("bag-1");

        Product expensiveBag = new Product(
                "ProLeather Executive Laptop Bag",
                "Premium leather laptop bag.",
                new BigDecimal("4999.00"),
                10,
                "img2",
                "cat-bags",
                false,
                true
        );
        expensiveBag.setId("bag-2");

        when(productRepository.findByActiveTrue()).thenReturn(List.of(bagUnder2000, expensiveBag));
        when(categoryService.getCategoryNameMap()).thenReturn(Map.of("cat-bags", "Travel & Bags"));

        AiAssistantResponse response = aiAssistantService.askAssistant(
                new AiAssistantRequest("Suggest a laptop bag under 2000 rupees"),
                "client-1"
        );

        assertThat(response.referencedProductIds()).containsExactly("bag-1");
        assertThat(response.answer()).contains("UrbanShield 15.6-inch Laptop Bag");
        assertThat(response.answer()).contains("1699.00");
        assertThat(response.answer()).doesNotContain("ProLeather");
    }

    @Test
    void answersStorePolicyQuestions() {
        when(productRepository.findByActiveTrue()).thenReturn(List.of());

        AiAssistantResponse response = aiAssistantService.askAssistant(
                new AiAssistantRequest("What is the return policy?"),
                "client-2"
        );

        assertThat(response.answer()).contains("7 days");
    }

    @Test
    void handlesUnknownProductWithoutInventingDetails() {
        when(productRepository.findByActiveTrue()).thenReturn(List.of());

        AiAssistantResponse response = aiAssistantService.askAssistant(
                new AiAssistantRequest("Do you have a quantum flux capacitor under 500?"),
                "client-unknown"
        );

        assertThat(response.referencedProductIds()).isEmpty();
        assertThat(response.answer()).contains("could not find any active products");
    }

    @Test
    void enforcesRateLimit() {
        when(productRepository.findByActiveTrue()).thenReturn(List.of());

        AiAssistantRequest req = new AiAssistantRequest("What is the shipping policy?");
        aiAssistantService.askAssistant(req, "spammer");
        aiAssistantService.askAssistant(req, "spammer");
        aiAssistantService.askAssistant(req, "spammer");

        assertThatThrownBy(() -> aiAssistantService.askAssistant(req, "spammer"))
                .isInstanceOf(RateLimitExceededException.class);
    }
}
