package com.yoedu.backend.course.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateCourseRequest(

        @NotBlank
        @Size(max = 20)
        String courseCode,

        @NotBlank
        @Size(max = 100)
        String name,

        @Size(max = 500)
        String description,

        @NotNull
        @DecimalMin(value = "0.0")
        BigDecimal tuitionFee,

        @NotNull
        @Positive
        Integer totalSessions
) {
}