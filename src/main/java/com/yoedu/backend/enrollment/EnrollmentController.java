package com.yoedu.backend.enrollment;

import com.yoedu.backend.enrollment.dto.CreateEnrollmentRequest;
import com.yoedu.backend.enrollment.dto.EnrollmentResponse;
import com.yoedu.backend.enrollment.dto.UpdateEnrollmentStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(
            EnrollmentService enrollmentService
    ) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> create(
            @Valid @RequestBody CreateEnrollmentRequest request
    ) {
        EnrollmentResponse response =
                enrollmentService.create(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/enrollments/" + response.id()
                ))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                enrollmentService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>> getAll(
            @RequestParam(required = false) Long courseClassId,
            @RequestParam(required = false) Long studentId
    ) {
        return ResponseEntity.ok(
                enrollmentService.getAll(
                        courseClassId,
                        studentId
                )
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EnrollmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody
            UpdateEnrollmentStatusRequest request
    ) {
        return ResponseEntity.ok(
                enrollmentService.updateStatus(id, request)
        );
    }
}