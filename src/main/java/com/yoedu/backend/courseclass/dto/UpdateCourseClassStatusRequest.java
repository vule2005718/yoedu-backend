package com.yoedu.backend.courseclass.dto;

import com.yoedu.backend.courseclass.CourseClassStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCourseClassStatusRequest(
        @NotNull CourseClassStatus status
) {
}