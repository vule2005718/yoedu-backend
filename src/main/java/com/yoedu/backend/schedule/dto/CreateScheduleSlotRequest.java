package com.yoedu.backend.schedule.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record CreateScheduleSlotRequest(

        @NotBlank
        @Size(max = 20)
        String slotCode,

        @NotNull
        @Min(2)
        @Max(8)
        Byte weekday,

        @NotNull
        LocalTime startTime,

        @NotNull
        LocalTime endTime,

        @Size(max = 255)
        String note
) {
}