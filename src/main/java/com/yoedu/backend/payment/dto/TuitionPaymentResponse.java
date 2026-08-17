package com.yoedu.backend.payment.dto;

import com.yoedu.backend.payment.PaymentMethod;
import com.yoedu.backend.payment.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TuitionPaymentResponse(
        Long id,
        Long enrollmentId,
        Long studentId,
        String studentCode,
        String studentName,
        Long courseClassId,
        String courseClassCode,
        BigDecimal amount,
        LocalDateTime paidAt,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String referenceCode,
        String note,
        LocalDateTime createdAt
) {
}
