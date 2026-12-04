package com.smartcart.product.repository;

import com.smartcart.product.document.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByActiveTrue();

    List<Product> findTop8ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc();

    List<Product> findTop8ByActiveTrueOrderByCreatedAtDesc();

    long countByActiveTrue();

    long countByStockQuantityLessThanEqual(int threshold);
}
