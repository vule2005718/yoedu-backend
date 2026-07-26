package com.yoedu.backend.teacher.dto;

import com.yoedu.backend.teacher.TeacherRole;

import java.time.LocalDateTime;

public record TeacherResponse(
        Long id,
        String teacherCode,
        String fullName,
        String phone,
        String email,
        TeacherRole teacherRole,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}