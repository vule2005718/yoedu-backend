package com.yoedu.backend.room;

import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.room.dto.CreateRoomRequest;
import com.yoedu.backend.room.dto.RoomResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RoomService {

    private final RoomRepository roomRepository;
    private final EntityManager entityManager;

    public RoomService(
            RoomRepository roomRepository,
            EntityManager entityManager
    ) {
        this.roomRepository = roomRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public RoomResponse create(CreateRoomRequest request) {
        if (roomRepository.existsByRoomCode(request.roomCode())) {
            throw new ResourceConflictException(
                    "Room code already exists: " + request.roomCode()
            );
        }

        Room room = new Room();
        room.setRoomCode(request.roomCode());
        room.setName(request.name());
        room.setCapacity(request.capacity());
        room.setDescription(request.description());

        Room savedRoom = roomRepository.saveAndFlush(room);

        entityManager.refresh(savedRoom);

        return toResponse(savedRoom);
    }

    public RoomResponse getById(Long id) {
        return toResponse(findRoom(id));
    }

    public List<RoomResponse> getAll() {
        return roomRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Room findRoom(Long id) {
        return roomRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found with id: " + id
                        )
                );
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(
                room.getId(),
                room.getRoomCode(),
                room.getName(),
                room.getCapacity(),
                room.getDescription(),
                room.getCreatedAt(),
                room.getUpdatedAt()
        );
    }
}