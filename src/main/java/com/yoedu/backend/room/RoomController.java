package com.yoedu.backend.room;

import com.yoedu.backend.room.dto.CreateRoomRequest;
import com.yoedu.backend.room.dto.RoomResponse;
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
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public ResponseEntity<RoomResponse> create(
            @Valid @RequestBody CreateRoomRequest request
    ) {
        RoomResponse response = roomService.create(request);

        return ResponseEntity
                .created(URI.create(
                        "/api/rooms/" + response.id()
                ))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RoomResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                roomService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<RoomResponse>> getAll() {
        return ResponseEntity.ok(
                roomService.getAll()
        );
    }
}