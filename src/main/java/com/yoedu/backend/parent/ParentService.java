package com.yoedu.backend.parent;

import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.parent.dto.CreateParentRequest;
import com.yoedu.backend.parent.dto.ParentResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ParentService {

    private final ParentRepository parentRepository;
    private final EntityManager entityManager;

    public ParentService(
            ParentRepository parentRepository,
            EntityManager entityManager
    ) {
        this.parentRepository = parentRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public ParentResponse create(CreateParentRequest request) {
        if (parentRepository.existsByPhone(request.phone())) {
            throw new DuplicateParentPhoneException(
                    "Parent phone already exists: " + request.phone()
            );
        }

        Parent parent = new Parent();
        parent.setFullName(request.fullName());
        parent.setPhone(request.phone());
        parent.setEmail(request.email());
        parent.setAddress(request.address());

        Parent savedParent = parentRepository.saveAndFlush(parent);

        entityManager.refresh(savedParent);

        return toResponse(savedParent);
    }

    public ParentResponse getById(Long id) {
        return toResponse(findParent(id));
    }

    public List<ParentResponse> getAll() {
        return parentRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Parent findParent(Long id) {
        return parentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent not found with id: " + id
                        )
                );
    }

    private ParentResponse toResponse(Parent parent) {
        return new ParentResponse(
                parent.getId(),
                parent.getFullName(),
                parent.getPhone(),
                parent.getEmail(),
                parent.getAddress(),
                parent.getCreatedAt(),
                parent.getUpdatedAt()
        );
    }
}