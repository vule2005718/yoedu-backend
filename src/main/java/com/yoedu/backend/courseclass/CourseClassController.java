package com.yoedu.backend.courseclass;

import com.yoedu.backend.courseclass.dto.CreateCourseClassRequest;
import com.yoedu.backend.courseclass.dto.CourseClassResponse;
import com.yoedu.backend.courseclass.dto.UpdateCourseClassStatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/course-classes")
public class CourseClassController {

    private final CourseClassService courseClassService;

    public CourseClassController(
            CourseClassService courseClassService
    ) {
        this.courseClassService = courseClassService;
    }

    @PostMapping
    public ResponseEntity<CourseClassResponse> create(
            @Valid @RequestBody CreateCourseClassRequest request
    ) {
        CourseClassResponse response =
                courseClassService.create(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/course-classes/" + response.id()
                ))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseClassResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                courseClassService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<CourseClassResponse>> getAll(
            @RequestParam(required = false) Long courseId
    ) {
        return ResponseEntity.ok(
                courseClassService.getAll(courseId)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CourseClassResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCourseClassStatusRequest request
    ) {
        return ResponseEntity.ok(
                courseClassService.updateStatus(id, request)
        );
    }
}