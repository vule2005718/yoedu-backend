package com.yoedu.backend.attendance.dto;

import com.yoedu.backend.attendance.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MarkAttendanceRequest(
        @NotNull Long enrollmentId,
        @NotNull LocalDate attendanceDate,
        @NotNull AttendanceStatus status,
        @Size(max = 255) String note
) {
}
