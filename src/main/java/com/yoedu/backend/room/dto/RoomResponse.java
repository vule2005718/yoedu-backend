package com.yoedu.backend.room.dto;

import java.time.LocalDateTime;

public record RoomResponse(
        Long id,
        String roomCode,
        String name,
        Integer capacity,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}