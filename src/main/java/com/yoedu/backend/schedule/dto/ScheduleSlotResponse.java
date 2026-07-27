package com.yoedu.backend.schedule.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record ScheduleSlotResponse(
        Long id,
        String slotCode,
        Byte weekday,
        LocalTime startTime,
        LocalTime endTime,
        String note,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}