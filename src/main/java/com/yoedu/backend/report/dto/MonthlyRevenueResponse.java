package com.yoedu.backend.report.dto;

import java.math.BigDecimal;

public record MonthlyRevenueResponse(
        String month,
        BigDecimal revenue
) {
}
