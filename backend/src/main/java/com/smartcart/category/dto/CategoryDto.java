package com.smartcart.category.dto;

public record CategoryDto(
        String id,
        String name,
        String description,
        boolean active
) {
}
