package com.smartcart.ai.service;

import com.smartcart.category.service.CategoryService;
import com.smartcart.product.document.Product;
import com.smartcart.product.dto.ProductDto;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.product.service.ProductService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ProductRetrievalService {

    private static final Pattern UNDER_PRICE_PATTERN = Pattern.compile(
            "(?:under|below|less than|max|upto|up to|within|budget)\\s*(?:rs\\.?|inr|₹)?\\s*(\\d+(?:\\.\\d+)?)",
            Pattern.CASE_INSENSITIVE
    );
    private static final Pattern ABOVE_PRICE_PATTERN = Pattern.compile(
            "(?:above|over|more than|min|at least)\\s*(?:rs\\.?|inr|₹)?\\s*(\\d+(?:\\.\\d+)?)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "is", "are", "can", "you", "me", "my", "for", "of", "in", "on", "to",
            "with", "and", "or", "show", "suggest", "recommend", "find", "search", "looking",
            "want", "need", "best", "good", "please", "tell", "about", "what", "which", "does",
            "this", "these", "those", "two", "compare", "comparison", "between", "products",
            "product", "under", "below", "less", "than", "above", "over", "more", "budget",
            "rs", "inr", "rupees", "rupee", "price", "priced", "available", "stock", "have", "has"
    );

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductService productService;

    public ProductRetrievalService(
            ProductRepository productRepository,
            CategoryService categoryService,
            ProductService productService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.productService = productService;
    }

    public List<ProductDto> retrieveRelevantProducts(String userMessage, int limit) {
        List<Product> activeProducts = productRepository.findByActiveTrue();
        if (activeProducts.isEmpty()) {
            return List.of();
        }

        Map<String, String> categoryNames = categoryService.getCategoryNameMap();
        BigDecimal maxPrice = extractPrice(UNDER_PRICE_PATTERN, userMessage);
        BigDecimal minPrice = extractPrice(ABOVE_PRICE_PATTERN, userMessage);
        List<String> keywords = extractKeywords(userMessage);

        List<ScoredProduct> scored = activeProducts.stream()
                .map(p -> productService.toDto(p, categoryNames))
                .filter(dto -> maxPrice == null || dto.price().compareTo(maxPrice) <= 0)
                .filter(dto -> minPrice == null || dto.price().compareTo(minPrice) >= 0)
                .map(dto -> new ScoredProduct(dto, scoreProduct(dto, keywords)))
                .filter(sp -> keywords.isEmpty() || sp.score() > 0)
                .sorted(Comparator.comparingInt(ScoredProduct::score).reversed()
                        .thenComparing(sp -> sp.product().price()))
                .limit(limit)
                .toList();

        if (!scored.isEmpty()) {
            return scored.stream().map(ScoredProduct::product).toList();
        }

        // If keywords were too specific but budget matched, return budget-matching products.
        if (maxPrice != null || minPrice != null) {
            return activeProducts.stream()
                    .map(p -> productService.toDto(p, categoryNames))
                    .filter(dto -> maxPrice == null || dto.price().compareTo(maxPrice) <= 0)
                    .filter(dto -> minPrice == null || dto.price().compareTo(minPrice) >= 0)
                    .sorted(Comparator.comparing(ProductDto::price))
                    .limit(limit)
                    .toList();
        }

        return List.of();
    }

    private BigDecimal extractPrice(Pattern pattern, String message) {
        Matcher matcher = pattern.matcher(message);
        if (matcher.find()) {
            try {
                return new BigDecimal(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private List<String> extractKeywords(String message) {
        String cleaned = message.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", " ");
        return List.of(cleaned.split("\\s+")).stream()
                .filter(token -> token.length() >= 2)
                .filter(token -> !STOP_WORDS.contains(token))
                .filter(token -> !token.matches("\\d+"))
                .distinct()
                .toList();
    }

    private int scoreProduct(ProductDto product, List<String> keywords) {
        if (keywords.isEmpty()) {
            return 1;
        }
        String nameLower = product.name().toLowerCase(Locale.ROOT);
        String descLower = product.description().toLowerCase(Locale.ROOT);
        String catLower = product.categoryName().toLowerCase(Locale.ROOT);

        int score = 0;
        for (String kw : keywords) {
            String singular = kw.endsWith("s") && kw.length() > 3 ? kw.substring(0, kw.length() - 1) : kw;
            if (nameLower.contains(kw) || nameLower.contains(singular)) {
                score += 5;
            }
            if (catLower.contains(kw) || catLower.contains(singular)) {
                score += 3;
            }
            if (descLower.contains(kw) || descLower.contains(singular)) {
                score += 2;
            }
        }
        return score;
    }

    private record ScoredProduct(ProductDto product, int score) {
    }
}
