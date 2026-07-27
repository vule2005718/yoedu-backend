package com.yoedu.backend.schedule;

import com.yoedu.backend.schedule.dto.CreateScheduleSlotRequest;
import com.yoedu.backend.schedule.dto.ScheduleSlotResponse;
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
@RequestMapping("/api/schedule-slots")
public class ScheduleSlotController {

    private final ScheduleSlotService scheduleSlotService;

    public ScheduleSlotController(
            ScheduleSlotService scheduleSlotService
    ) {
        this.scheduleSlotService = scheduleSlotService;
    }

    @PostMapping
    public ResponseEntity<ScheduleSlotResponse> create(
            @Valid @RequestBody CreateScheduleSlotRequest request
    ) {
        ScheduleSlotResponse response =
                scheduleSlotService.create(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/schedule-slots/" + response.id()
                ))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleSlotResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                scheduleSlotService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<ScheduleSlotResponse>> getAll() {
        return ResponseEntity.ok(
                scheduleSlotService.getAll()
        );
    }
}