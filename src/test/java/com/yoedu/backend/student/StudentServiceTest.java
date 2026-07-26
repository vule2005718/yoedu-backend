package com.yoedu.backend.student;

import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.parent.Parent;
import com.yoedu.backend.parent.ParentRepository;
import com.yoedu.backend.student.dto.CreateStudentRequest;
import com.yoedu.backend.student.dto.StudentResponse;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private ParentRepository parentRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private StudentService studentService;

    @Test
    void shouldCreateStudentWithParent() {
        CreateStudentRequest request = request("HS001", 1L);
        Parent parent = parent();

        when(studentRepository.existsByStudentCode(request.studentCode()))
                .thenReturn(false);
        when(parentRepository.findById(request.parentId()))
                .thenReturn(Optional.of(parent));
        when(studentRepository.saveAndFlush(any(Student.class)))
                .thenAnswer(invocation -> {
                    Student student = invocation.getArgument(0);
                    student.setId(1L);
                    student.setCreatedAt(LocalDateTime.now());
                    student.setUpdatedAt(LocalDateTime.now());
                    return student;
                });

        StudentResponse response = studentService.create(request);

        ArgumentCaptor<Student> captor =
                ArgumentCaptor.forClass(Student.class);

        verify(studentRepository).saveAndFlush(captor.capture());
        verify(entityManager).refresh(captor.getValue());

        Student savedStudent = captor.getValue();

        assertEquals(parent, savedStudent.getParent());
        assertEquals(StudentStatus.ACTIVE, savedStudent.getStatus());
        assertEquals(parent.getId(), response.parentId());
        assertEquals(parent.getFullName(), response.parentFullName());
        assertEquals(request.latestScore(), response.latestScore());
    }

    @Test
    void shouldRejectDuplicateStudentCode() {
        CreateStudentRequest request = request("HS001", 1L);

        when(studentRepository.existsByStudentCode(request.studentCode()))
                .thenReturn(true);

        assertThrows(
                DuplicateStudentCodeException.class,
                () -> studentService.create(request)
        );

        verify(parentRepository, never()).findById(any(Long.class));
        verify(studentRepository, never())
                .saveAndFlush(any(Student.class));
    }

    @Test
    void shouldRejectMissingParent() {
        CreateStudentRequest request = request("HS002", 999999L);

        when(studentRepository.existsByStudentCode(request.studentCode()))
                .thenReturn(false);
        when(parentRepository.findById(request.parentId()))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> studentService.create(request)
        );

        verify(studentRepository, never())
                .saveAndFlush(any(Student.class));
    }

    private CreateStudentRequest request(
            String studentCode,
            Long parentId
    ) {
        return new CreateStudentRequest(
                studentCode,
                "Nguyen Minh An",
                LocalDate.of(2012, 5, 20),
                StudentGender.MALE,
                "Lop 8",
                "THCS YOEDU",
                null,
                parentId,
                new BigDecimal("8.75"),
                "Hoc sinh moi"
        );
    }

    private Parent parent() {
        Parent parent = new Parent();
        parent.setId(1L);
        parent.setFullName("Nguyen Van Minh");
        parent.setPhone("0905000001");
        return parent;
    }
}
