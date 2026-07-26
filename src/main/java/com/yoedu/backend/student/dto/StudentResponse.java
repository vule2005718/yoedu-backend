package com.yoedu.backend.student.dto;

import com.yoedu.backend.student.StudentGender;
import com.yoedu.backend.student.StudentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String studentCode,
        String fullName,
        LocalDate dateOfBirth,
        StudentGender gender,
        String gradeLevel,
        String schoolName,
        String phone,
        Long parentId,
        String parentFullName,
        StudentStatus status,
        BigDecimal latestScore,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}