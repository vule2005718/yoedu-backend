package com.yoedu.backend.enrollment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateEnrollmentRequest(

        @NotNull
        @Positive
        Long studentId,

        @NotNull
        @Positive
        Long courseClassId,

        @NotNull
        LocalDate enrolledAt,

        @Size(max = 255)
        String note
) {
}