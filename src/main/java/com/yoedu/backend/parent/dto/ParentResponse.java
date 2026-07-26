package com.yoedu.backend.parent.dto;

import java.time.LocalDateTime;

public record ParentResponse(
        Long id,
        String fullName,
        String phone,
        String email,
        String address,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}