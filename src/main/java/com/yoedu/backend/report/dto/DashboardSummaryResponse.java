package com.yoedu.backend.report.dto;

import java.math.BigDecimal;

public record DashboardSummaryResponse(
        long totalStudents,
        long activeClasses,
        long totalEnrollments,
        long attendanceRecords,
        BigDecimal attendanceRate,
        BigDecimal totalRevenue,
        BigDecimal outstandingTuition
) {
}
