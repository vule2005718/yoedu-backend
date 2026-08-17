package com.yoedu.backend.report;

import com.yoedu.backend.attendance.AttendanceRepository;
import com.yoedu.backend.courseclass.CourseClassRepository;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.payment.PaymentStatus;
import com.yoedu.backend.payment.TuitionPayment;
import com.yoedu.backend.payment.TuitionPaymentRepository;
import com.yoedu.backend.report.dto.MonthlyRevenueResponse;
import com.yoedu.backend.student.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {
    @Mock StudentRepository studentRepository;
    @Mock CourseClassRepository courseClassRepository;
    @Mock EnrollmentRepository enrollmentRepository;
    @Mock AttendanceRepository attendanceRepository;
    @Mock TuitionPaymentRepository paymentRepository;

    @Test
    void shouldGroupPaidRevenueByMonth() {
        TuitionPayment january = payment(new BigDecimal("1000000"), LocalDateTime.of(2026, 1, 5, 9, 0));
        TuitionPayment february = payment(new BigDecimal("500000"), LocalDateTime.of(2026, 2, 10, 9, 0));
        when(paymentRepository.findAllByPaidAtGreaterThanEqualAndPaidAtLessThanAndStatus(
                any(), any(), org.mockito.ArgumentMatchers.eq(PaymentStatus.PAID)))
                .thenReturn(List.of(january, february));

        DashboardService service = new DashboardService(studentRepository, courseClassRepository,
                enrollmentRepository, attendanceRepository, paymentRepository);
        List<MonthlyRevenueResponse> result = service.getMonthlyRevenue(2026);

        assertEquals(new BigDecimal("1000000"), result.get(0).revenue());
        assertEquals(new BigDecimal("500000"), result.get(1).revenue());
        assertEquals(BigDecimal.ZERO, result.get(2).revenue());
    }

    private TuitionPayment payment(BigDecimal amount, LocalDateTime paidAt) {
        TuitionPayment payment = new TuitionPayment();
        payment.setAmount(amount);
        payment.setPaidAt(paidAt);
        payment.setStatus(PaymentStatus.PAID);
        return payment;
    }
}
