package com.yoedu.backend.enrollment.dto;

import com.yoedu.backend.enrollment.EnrollmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateEnrollmentStatusRequest(

        @NotNull
        EnrollmentStatus status,

        @Size(max = 255)
        String note
) {
}