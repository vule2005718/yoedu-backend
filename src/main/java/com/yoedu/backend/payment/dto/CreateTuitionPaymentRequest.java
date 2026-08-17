package com.yoedu.backend.payment.dto;

import com.yoedu.backend.payment.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateTuitionPaymentRequest(
        @NotNull Long enrollmentId,
        @NotNull @DecimalMin(value = "0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
        @NotNull LocalDateTime paidAt,
        @NotNull PaymentMethod paymentMethod,
        @Size(max = 50) String referenceCode,
        @Size(max = 255) String note
) {
}
