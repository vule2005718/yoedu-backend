package com.yoedu.backend.teacher;

import com.yoedu.backend.teacher.dto.CreateTeacherRequest;
import com.yoedu.backend.teacher.dto.TeacherResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @PostMapping
    public ResponseEntity<TeacherResponse> create(
            @Valid @RequestBody CreateTeacherRequest request
    ) {
        TeacherResponse response = teacherService.create(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/teachers/" + response.id()
                ))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                teacherService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<TeacherResponse>> getAll() {
        return ResponseEntity.ok(
                teacherService.getAll()
        );
    }
}