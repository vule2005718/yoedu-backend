package com.yoedu.backend.payment.dto;

import java.math.BigDecimal;

public record TuitionBalanceResponse(
        Long enrollmentId,
        BigDecimal tuitionFee,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        boolean fullyPaid
) {
}
