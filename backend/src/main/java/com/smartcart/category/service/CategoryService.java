package com.smartcart.category.service;

import com.smartcart.category.document.Category;
import com.smartcart.category.dto.CategoryDto;
import com.smartcart.category.dto.CategoryRequest;
import com.smartcart.category.repository.CategoryRepository;
import com.smartcart.exception.DuplicateResourceException;
import com.smartcart.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(this::toDto)
                .toList();
    }

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc().stream()
                .map(this::toDto)
                .toList();
    }

    public Category getByIdOrThrow(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    public Map<String, String> getCategoryNameMap() {
        return categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
    }

    public CategoryDto createCategory(CategoryRequest request) {
        String trimmedName = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("Category already exists with name: " + trimmedName);
        }
        Category category = new Category(
                trimmedName,
                request.description() != null ? request.description().trim() : "",
                request.active() == null || request.active()
        );
        return toDto(categoryRepository.save(category));
    }

    public CategoryDto updateCategory(String id, CategoryRequest request) {
        Category category = getByIdOrThrow(id);
        String trimmedName = request.name().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(trimmedName, id)) {
            throw new DuplicateResourceException("Category already exists with name: " + trimmedName);
        }
        category.setName(trimmedName);
        category.setDescription(request.description() != null ? request.description().trim() : "");
        if (request.active() != null) {
            category.setActive(request.active());
        }
        return toDto(categoryRepository.save(category));
    }

    public CategoryDto setCategoryActive(String id, boolean active) {
        Category category = getByIdOrThrow(id);
        category.setActive(active);
        return toDto(categoryRepository.save(category));
    }

    public CategoryDto toDto(Category category) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive()
        );
    }
}
