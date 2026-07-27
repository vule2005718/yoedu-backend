package com.yoedu.backend.room;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository
        extends JpaRepository<Room, Long> {

    boolean existsByRoomCode(String roomCode);
}