package com.yoedu.backend.courseclass.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCourseClassRequest(

        @NotBlank
        @Size(max = 20)
        String classCode,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        @Positive
        Long courseId,

        @NotNull
        @Positive
        Long roomId,

        @NotNull
        @Positive
        Long scheduleSlotId,

        @NotNull
        @Positive
        Long mainTeacherId,

        @Positive
        Long assistantTeacherId,

        @NotNull
        LocalDate startDate,

        LocalDate endDate,

        @NotNull
        @Positive
        Integer maxStudents,

        @NotNull
        @DecimalMin("0.0")
        BigDecimal tuitionFee
) {
}