package com.yoedu.backend.attendance;

import com.yoedu.backend.attendance.dto.AttendanceResponse;
import com.yoedu.backend.attendance.dto.MarkAttendanceRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse mark(@Valid @RequestBody MarkAttendanceRequest request) {
        return attendanceService.mark(request);
    }

    @GetMapping
    public List<AttendanceResponse> getAll(
            @RequestParam(required = false) Long courseClassId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) LocalDate date) {
        return attendanceService.getAll(courseClassId, studentId, date);
    }
}
