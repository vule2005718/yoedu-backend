package com.yoedu.backend.attendance.dto;

import com.yoedu.backend.attendance.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long enrollmentId,
        Long studentId,
        String studentCode,
        String studentName,
        Long courseClassId,
        String courseClassCode,
        LocalDate attendanceDate,
        AttendanceStatus status,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
