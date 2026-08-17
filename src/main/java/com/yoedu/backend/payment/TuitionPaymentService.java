package com.yoedu.backend.payment;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.enrollment.Enrollment;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import com.yoedu.backend.payment.dto.CreateTuitionPaymentRequest;
import com.yoedu.backend.payment.dto.TuitionBalanceResponse;
import com.yoedu.backend.payment.dto.TuitionPaymentResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TuitionPaymentService {
    private final TuitionPaymentRepository paymentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TuitionPaymentMapper paymentMapper;
    private final EntityManager entityManager;

    public TuitionPaymentService(TuitionPaymentRepository paymentRepository,
                                 EnrollmentRepository enrollmentRepository,
                                 TuitionPaymentMapper paymentMapper,
                                 EntityManager entityManager) {
        this.paymentRepository = paymentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.paymentMapper = paymentMapper;
        this.entityManager = entityManager;
    }

    @Transactional
    public TuitionPaymentResponse create(CreateTuitionPaymentRequest request) {
        Enrollment enrollment = findEnrollment(request.enrollmentId());
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new InvalidBusinessRuleException("Cannot collect tuition for a dropped enrollment");
        }
        if (request.referenceCode() != null
                && paymentRepository.existsByReferenceCode(request.referenceCode())) {
            throw new ResourceConflictException("Payment reference already exists: " + request.referenceCode());
        }

        TuitionBalanceResponse balance = getBalance(enrollment);
        if (request.amount().compareTo(balance.remainingAmount()) > 0) {
            throw new InvalidBusinessRuleException("Payment amount exceeds remaining tuition");
        }

        TuitionPayment payment = new TuitionPayment();
        payment.setEnrollment(enrollment);
        payment.setAmount(request.amount());
        payment.setPaidAt(request.paidAt());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PAID);
        payment.setReferenceCode(request.referenceCode());
        payment.setNote(request.note());

        TuitionPayment saved = paymentRepository.saveAndFlush(payment);
        entityManager.refresh(saved);
        return paymentMapper.toResponse(saved);
    }

    public List<TuitionPaymentResponse> getAll(Long enrollmentId) {
        List<TuitionPayment> payments = enrollmentId == null
                ? paymentRepository.findAll()
                : paymentRepository.findAllByEnrollment_IdOrderByPaidAtDesc(enrollmentId);
        return payments.stream().map(paymentMapper::toResponse).toList();
    }

    public TuitionBalanceResponse getBalance(Long enrollmentId) {
        return getBalance(findEnrollment(enrollmentId));
    }

    private TuitionBalanceResponse getBalance(Enrollment enrollment) {
        BigDecimal tuition = enrollment.getCourseClass().getTuitionFee();
        BigDecimal paid = paymentRepository.findAllByEnrollment_IdOrderByPaidAtDesc(enrollment.getId())
                .stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PAID)
                .map(TuitionPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal remaining = tuition.subtract(paid).max(BigDecimal.ZERO);
        return new TuitionBalanceResponse(
                enrollment.getId(), tuition, paid, remaining, remaining.signum() == 0);
    }

    private Enrollment findEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found with id: " + id));
    }
}
