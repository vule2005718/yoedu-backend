package com.yoedu.backend.teacher;

import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.teacher.dto.CreateTeacherRequest;
import com.yoedu.backend.teacher.dto.TeacherResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final EntityManager entityManager;

    public TeacherService(
            TeacherRepository teacherRepository,
            EntityManager entityManager
    ) {
        this.teacherRepository = teacherRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public TeacherResponse create(CreateTeacherRequest request) {
        if (teacherRepository.existsByTeacherCode(
                request.teacherCode()
        )) {
            throw new DuplicateTeacherException(
                    "Teacher code already exists: "
                            + request.teacherCode()
            );
        }

        if (teacherRepository.existsByPhone(request.phone())) {
            throw new DuplicateTeacherException(
                    "Teacher phone already exists: "
                            + request.phone()
            );
        }

        Teacher teacher = new Teacher();
        teacher.setTeacherCode(request.teacherCode());
        teacher.setFullName(request.fullName());
        teacher.setPhone(request.phone());
        teacher.setEmail(request.email());
        teacher.setTeacherRole(request.teacherRole());
        teacher.setActive(true);

        Teacher savedTeacher =
                teacherRepository.saveAndFlush(teacher);

        entityManager.refresh(savedTeacher);

        return toResponse(savedTeacher);
    }

    public TeacherResponse getById(Long id) {
        return toResponse(findTeacher(id));
    }

    public List<TeacherResponse> getAll() {
        return teacherRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Teacher not found with id: " + id
                        )
                );
    }

    private TeacherResponse toResponse(Teacher teacher) {
        return new TeacherResponse(
                teacher.getId(),
                teacher.getTeacherCode(),
                teacher.getFullName(),
                teacher.getPhone(),
                teacher.getEmail(),
                teacher.getTeacherRole(),
                teacher.isActive(),
                teacher.getCreatedAt(),
                teacher.getUpdatedAt()
        );
    }
}