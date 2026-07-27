package com.yoedu.backend.room.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(

        @NotBlank
        @Size(max = 20)
        String roomCode,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        @Positive
        Integer capacity,

        @Size(max = 255)
        String description
) {
}