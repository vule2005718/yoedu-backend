package com.yoedu.backend.student;

import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.parent.Parent;
import com.yoedu.backend.parent.ParentRepository;
import com.yoedu.backend.student.dto.CreateStudentRequest;
import com.yoedu.backend.student.dto.StudentResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final EntityManager entityManager;

    public StudentService(
            StudentRepository studentRepository,
            ParentRepository parentRepository,
            EntityManager entityManager
    ) {
        this.studentRepository = studentRepository;
        this.parentRepository = parentRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public StudentResponse create(CreateStudentRequest request) {
        if (studentRepository.existsByStudentCode(
                request.studentCode()
        )) {
            throw new DuplicateStudentCodeException(
                    "Student code already exists: "
                            + request.studentCode()
            );
        }

        Parent parent = findOptionalParent(request.parentId());

        Student student = new Student();
        student.setStudentCode(request.studentCode());
        student.setFullName(request.fullName());
        student.setDateOfBirth(request.dateOfBirth());
        student.setGender(request.gender());
        student.setGradeLevel(request.gradeLevel());
        student.setSchoolName(request.schoolName());
        student.setPhone(request.phone());
        student.setParent(parent);
        student.setStatus(StudentStatus.ACTIVE);
        student.setLatestScore(request.latestScore());
        student.setNote(request.note());

        Student savedStudent =
                studentRepository.saveAndFlush(student);

        entityManager.refresh(savedStudent);

        return toResponse(savedStudent);
    }

    public StudentResponse getById(Long id) {
        return toResponse(findStudent(id));
    }

    public List<StudentResponse> getAll(Long parentId) {
        List<Student> students;

        if (parentId == null) {
            students = studentRepository.findAll();
        } else {
            ensureParentExists(parentId);
            students =
                    studentRepository.findAllByParent_Id(parentId);
        }

        return students
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Parent findOptionalParent(Long parentId) {
        if (parentId == null) {
            return null;
        }

        return parentRepository
                .findById(parentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Parent not found with id: " + parentId
                        )
                );
    }

    private void ensureParentExists(Long parentId) {
        if (!parentRepository.existsById(parentId)) {
            throw new ResourceNotFoundException(
                    "Parent not found with id: " + parentId
            );
        }
    }

    private Student findStudent(Long id) {
        return studentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Student not found with id: " + id
                        )
                );
    }

    private StudentResponse toResponse(Student student) {
        Parent parent = student.getParent();

        return new StudentResponse(
                student.getId(),
                student.getStudentCode(),
                student.getFullName(),
                student.getDateOfBirth(),
                student.getGender(),
                student.getGradeLevel(),
                student.getSchoolName(),
                student.getPhone(),
                parent == null ? null : parent.getId(),
                parent == null ? null : parent.getFullName(),
                student.getStatus(),
                student.getLatestScore(),
                student.getNote(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}