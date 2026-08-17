package com.yoedu.backend.report;

import com.yoedu.backend.attendance.AttendanceRecord;
import com.yoedu.backend.attendance.AttendanceRepository;
import com.yoedu.backend.attendance.AttendanceStatus;
import com.yoedu.backend.courseclass.CourseClassRepository;
import com.yoedu.backend.courseclass.CourseClassStatus;
import com.yoedu.backend.enrollment.Enrollment;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import com.yoedu.backend.payment.PaymentStatus;
import com.yoedu.backend.payment.TuitionPayment;
import com.yoedu.backend.payment.TuitionPaymentRepository;
import com.yoedu.backend.report.dto.DashboardSummaryResponse;
import com.yoedu.backend.report.dto.MonthlyRevenueResponse;
import com.yoedu.backend.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final StudentRepository studentRepository;
    private final CourseClassRepository courseClassRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final TuitionPaymentRepository paymentRepository;

    public DashboardService(StudentRepository studentRepository,
                            CourseClassRepository courseClassRepository,
                            EnrollmentRepository enrollmentRepository,
                            AttendanceRepository attendanceRepository,
                            TuitionPaymentRepository paymentRepository) {
        this.studentRepository = studentRepository;
        this.courseClassRepository = courseClassRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.paymentRepository = paymentRepository;
    }

    public DashboardSummaryResponse getSummary() {
        List<AttendanceRecord> attendance = attendanceRepository.findAll();
        long attended = attendance.stream()
                .filter(record -> record.getStatus() == AttendanceStatus.PRESENT
                        || record.getStatus() == AttendanceStatus.LATE)
                .count();
        BigDecimal attendanceRate = attendance.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(attended * 100L)
                        .divide(BigDecimal.valueOf(attendance.size()), 2, RoundingMode.HALF_UP);

        BigDecimal revenue = paidPayments().stream()
                .map(TuitionPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expectedTuition = enrollmentRepository.findAll().stream()
                .filter(enrollment -> enrollment.getStatus() != EnrollmentStatus.DROPPED)
                .map(Enrollment::getCourseClass)
                .map(courseClass -> courseClass.getTuitionFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSummaryResponse(
                studentRepository.count(),
                courseClassRepository.countByStatusIn(
                        EnumSet.of(CourseClassStatus.OPEN, CourseClassStatus.ONGOING, CourseClassStatus.FULL)),
                enrollmentRepository.count(),
                attendance.size(),
                attendanceRate,
                revenue,
                expectedTuition.subtract(revenue).max(BigDecimal.ZERO));
    }

    public List<MonthlyRevenueResponse> getMonthlyRevenue(int year) {
        LocalDateTime from = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime to = from.plusYears(1);
        List<TuitionPayment> payments = paymentRepository
                .findAllByPaidAtGreaterThanEqualAndPaidAtLessThanAndStatus(from, to, PaymentStatus.PAID);

        return java.util.stream.IntStream.rangeClosed(1, 12)
                .mapToObj(month -> new MonthlyRevenueResponse(
                        Month.of(month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        payments.stream()
                                .filter(payment -> payment.getPaidAt().getMonthValue() == month)
                                .map(TuitionPayment::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add)))
                .toList();
    }

    private List<TuitionPayment> paidPayments() {
        return paymentRepository.findAllByStatus(PaymentStatus.PAID);
    }
}
