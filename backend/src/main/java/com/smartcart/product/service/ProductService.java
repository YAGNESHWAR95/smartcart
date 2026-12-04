package com.smartcart.product.service;

import com.smartcart.category.service.CategoryService;
import com.smartcart.exception.BadRequestException;
import com.smartcart.exception.ResourceNotFoundException;
import com.smartcart.product.document.Product;
import com.smartcart.product.dto.PageResponse;
import com.smartcart.product.dto.ProductDto;
import com.smartcart.product.dto.ProductRequest;
import com.smartcart.product.repository.ProductRepository;
import org.bson.types.Decimal128;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final MongoTemplate mongoTemplate;

    public ProductService(
            ProductRepository productRepository,
            CategoryService categoryService,
            MongoTemplate mongoTemplate) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.mongoTemplate = mongoTemplate;
    }

    public PageResponse<ProductDto> searchActiveProducts(
            String queryText,
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sortBy,
            int page,
            int size) {
        return queryProducts(queryText, categoryId, minPrice, maxPrice, true, sortBy, page, size);
    }

    public PageResponse<ProductDto> searchAllProductsAdmin(
            String queryText,
            String categoryId,
            Boolean active,
            String sortBy,
            int page,
            int size) {
        return queryProducts(queryText, categoryId, null, null, active, sortBy, page, size);
    }

    public List<ProductDto> getFeaturedProducts() {
        Map<String, String> categoryNames = categoryService.getCategoryNameMap();
        return productRepository.findTop8ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc()
                .stream()
                .map(p -> toDto(p, categoryNames))
                .toList();
    }

    public List<ProductDto> getLatestProducts() {
        Map<String, String> categoryNames = categoryService.getCategoryNameMap();
        return productRepository.findTop8ByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(p -> toDto(p, categoryNames))
                .toList();
    }

    public ProductDto getActiveProductById(String id) {
        Product product = getByIdOrThrow(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        return toDto(product, categoryService.getCategoryNameMap());
    }

    public ProductDto getAdminProductById(String id) {
        return toDto(getByIdOrThrow(id), categoryService.getCategoryNameMap());
    }

    public Product getByIdOrThrow(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    public ProductDto createProduct(ProductRequest request) {
        categoryService.getByIdOrThrow(request.categoryId());
        Product product = new Product(
                request.name().trim(),
                request.description().trim(),
                request.price().setScale(2, RoundingMode.HALF_UP),
                request.stockQuantity(),
                request.imageUrl().trim(),
                request.categoryId(),
                Boolean.TRUE.equals(request.featured()),
                request.active() == null || request.active()
        );
        Product saved = productRepository.save(product);
        return toDto(saved, categoryService.getCategoryNameMap());
    }

    public ProductDto updateProduct(String id, ProductRequest request) {
        Product product = getByIdOrThrow(id);
        categoryService.getByIdOrThrow(request.categoryId());

        product.setName(request.name().trim());
        product.setDescription(request.description().trim());
        product.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        product.setStockQuantity(request.stockQuantity());
        product.setImageUrl(request.imageUrl().trim());
        product.setCategoryId(request.categoryId());
        if (request.featured() != null) {
            product.setFeatured(request.featured());
        }
        if (request.active() != null) {
            product.setActive(request.active());
        }

        return toDto(productRepository.save(product), categoryService.getCategoryNameMap());
    }

    public ProductDto updateStock(String id, int stockQuantity) {
        if (stockQuantity < 0) {
            throw new BadRequestException("Stock quantity cannot be negative.");
        }
        Product product = getByIdOrThrow(id);
        product.setStockQuantity(stockQuantity);
        return toDto(productRepository.save(product), categoryService.getCategoryNameMap());
    }

    public ProductDto setProductActive(String id, boolean active) {
        Product product = getByIdOrThrow(id);
        product.setActive(active);
        return toDto(productRepository.save(product), categoryService.getCategoryNameMap());
    }

    private PageResponse<ProductDto> queryProducts(
            String queryText,
            String categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            String sortBy,
            int page,
            int size) {

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("Minimum price cannot be greater than maximum price.");
        }

        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));

        List<Criteria> criteriaList = new ArrayList<>();
        if (active != null) {
            criteriaList.add(Criteria.where("active").is(active));
        }
        if (categoryId != null && !categoryId.isBlank()) {
            criteriaList.add(Criteria.where("categoryId").is(categoryId.trim()));
        }
        if (queryText != null && !queryText.isBlank()) {
            String escaped = Pattern.quote(queryText.trim());
            criteriaList.add(new Criteria().orOperator(
                    Criteria.where("name").regex(escaped, "i"),
                    Criteria.where("description").regex(escaped, "i")
            ));
        }
        if (minPrice != null || maxPrice != null) {
            Criteria priceCriteria = Criteria.where("price");
            if (minPrice != null) {
                priceCriteria = priceCriteria.gte(new Decimal128(minPrice));
            }
            if (maxPrice != null) {
                priceCriteria = priceCriteria.lte(new Decimal128(maxPrice));
            }
            criteriaList.add(priceCriteria);
        }

        Query query = new Query();
        if (!criteriaList.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(criteriaList));
        }

        long totalElements = mongoTemplate.count(query, Product.class);
        Sort sort = resolveSort(sortBy);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        query.with(pageable);

        List<Product> products = mongoTemplate.find(query, Product.class);
        Map<String, String> categoryNames = categoryService.getCategoryNameMap();
        List<ProductDto> dtoList = products.stream()
                .map(p -> toDto(p, categoryNames))
                .toList();

        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / safeSize);
        boolean last = safePage + 1 >= totalPages;
        return new PageResponse<>(dtoList, safePage, safeSize, totalElements, totalPages, last);
    }

    private Sort resolveSort(String sortBy) {
        if (sortBy == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sortBy) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
            case "name_asc" -> Sort.by(Sort.Direction.ASC, "name");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    public ProductDto toDto(Product product, Map<String, String> categoryNames) {
        String categoryName = categoryNames.getOrDefault(product.getCategoryId(), "Uncategorized");
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                product.getCategoryId(),
                categoryName,
                product.isFeatured(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}
