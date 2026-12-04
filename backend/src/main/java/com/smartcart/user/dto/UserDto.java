package com.smartcart.user.dto;

import com.smartcart.user.document.Role;

import java.time.Instant;

public record UserDto(
        String id,
        String fullName,
        String email,
        Role role,
        Instant createdAt
) {
}
