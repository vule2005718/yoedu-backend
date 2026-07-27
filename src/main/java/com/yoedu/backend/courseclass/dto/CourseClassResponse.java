package com.yoedu.backend.courseclass.dto;

import com.yoedu.backend.courseclass.CourseClassStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CourseClassResponse(
        Long id,
        String classCode,
        String name,

        Long courseId,
        String courseCode,
        String courseName,

        Long roomId,
        String roomCode,

        Long scheduleSlotId,
        String scheduleSlotCode,

        Long mainTeacherId,
        String mainTeacherName,

        Long assistantTeacherId,
        String assistantTeacherName,

        LocalDate startDate,
        LocalDate endDate,
        Integer maxStudents,
        BigDecimal tuitionFee,
        CourseClassStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}