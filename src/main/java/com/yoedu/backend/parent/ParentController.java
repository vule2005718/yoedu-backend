package com.yoedu.backend.parent;

import com.yoedu.backend.parent.dto.CreateParentRequest;
import com.yoedu.backend.parent.dto.ParentResponse;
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
@RequestMapping("/api/parents")
public class ParentController {

    private final ParentService parentService;

    public ParentController(ParentService parentService) {
        this.parentService = parentService;
    }

    @PostMapping
    public ResponseEntity<ParentResponse> create(
            @Valid @RequestBody CreateParentRequest request
    ) {
        ParentResponse response = parentService.create(request);

        return ResponseEntity
                .created(URI.create("/api/parents/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParentResponse> getById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                parentService.getById(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<ParentResponse>> getAll() {
        return ResponseEntity.ok(
                parentService.getAll()
        );
    }
}