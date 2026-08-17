package com.yoedu.backend.payment;

import com.yoedu.backend.payment.dto.CreateTuitionPaymentRequest;
import com.yoedu.backend.payment.dto.TuitionBalanceResponse;
import com.yoedu.backend.payment.dto.TuitionPaymentResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tuition-payments")
public class TuitionPaymentController {
    private final TuitionPaymentService paymentService;

    public TuitionPaymentController(TuitionPaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TuitionPaymentResponse create(@Valid @RequestBody CreateTuitionPaymentRequest request) {
        return paymentService.create(request);
    }

    @GetMapping
    public List<TuitionPaymentResponse> getAll(@RequestParam(required = false) Long enrollmentId) {
        return paymentService.getAll(enrollmentId);
    }

    @GetMapping("/balance/{enrollmentId}")
    public TuitionBalanceResponse getBalance(@PathVariable Long enrollmentId) {
        return paymentService.getBalance(enrollmentId);
    }
}
