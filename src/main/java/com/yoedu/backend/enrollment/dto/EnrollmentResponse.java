package com.yoedu.backend.enrollment.dto;

import com.yoedu.backend.enrollment.EnrollmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,

        Long studentId,
        String studentCode,
        String studentName,

        Long courseClassId,
        String courseClassCode,
        String courseClassName,

        LocalDate enrolledAt,
        EnrollmentStatus status,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}