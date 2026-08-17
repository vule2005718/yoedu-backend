package com.yoedu.backend.payment;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.courseclass.CourseClass;
import com.yoedu.backend.enrollment.Enrollment;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import com.yoedu.backend.payment.dto.CreateTuitionPaymentRequest;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TuitionPaymentServiceTest {
    @Mock TuitionPaymentRepository paymentRepository;
    @Mock EnrollmentRepository enrollmentRepository;
    @Mock TuitionPaymentMapper paymentMapper;
    @Mock EntityManager entityManager;

    @Test
    void shouldRejectPaymentGreaterThanRemainingTuition() {
        TuitionPaymentService service = new TuitionPaymentService(
                paymentRepository, enrollmentRepository, paymentMapper, entityManager);
        Enrollment enrollment = enrollment();
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(paymentRepository.findAllByEnrollment_IdOrderByPaidAtDesc(1L)).thenReturn(List.of());

        CreateTuitionPaymentRequest request = new CreateTuitionPaymentRequest(
                1L, new BigDecimal("2500000"), LocalDateTime.now(),
                PaymentMethod.CASH, null, null);

        assertThrows(InvalidBusinessRuleException.class, () -> service.create(request));
        verify(paymentRepository, never()).saveAndFlush(org.mockito.ArgumentMatchers.any());
    }

    private Enrollment enrollment() {
        CourseClass courseClass = new CourseClass();
        courseClass.setTuitionFee(new BigDecimal("2000000"));
        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseClass(courseClass);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        return enrollment;
    }
}
