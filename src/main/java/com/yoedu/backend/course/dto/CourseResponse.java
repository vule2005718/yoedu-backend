package com.yoedu.backend.course.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CourseResponse(
        Long id,
        String courseCode,
        String name,
        String description,
        BigDecimal tuitionFee,
        Integer totalSessions,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}