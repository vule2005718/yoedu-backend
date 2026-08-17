package com.yoedu.backend.payment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TuitionPaymentRepository extends JpaRepository<TuitionPayment, Long> {
    boolean existsByReferenceCode(String referenceCode);
    List<TuitionPayment> findAllByEnrollment_IdOrderByPaidAtDesc(Long enrollmentId);
    List<TuitionPayment> findAllByPaidAtBetweenAndStatus(
            LocalDateTime from, LocalDateTime to, PaymentStatus status);
    List<TuitionPayment> findAllByPaidAtGreaterThanEqualAndPaidAtLessThanAndStatus(
            LocalDateTime from, LocalDateTime to, PaymentStatus status);
    List<TuitionPayment> findAllByStatus(PaymentStatus status);
}
