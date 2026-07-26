package com.yoedu.backend.teacher;

import com.yoedu.backend.teacher.dto.CreateTeacherRequest;
import com.yoedu.backend.teacher.dto.TeacherResponse;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private TeacherService teacherService;

    @Test
    void shouldCreateActiveTeacher() {
        CreateTeacherRequest request = new CreateTeacherRequest(
                "GV001",
                "Tran Minh Anh",
                "0906000001",
                "minhanh.teacher@yoedu.vn",
                TeacherRole.TEACHER
        );

        when(teacherRepository.existsByTeacherCode(request.teacherCode()))
                .thenReturn(false);
        when(teacherRepository.existsByPhone(request.phone()))
                .thenReturn(false);
        when(teacherRepository.saveAndFlush(any(Teacher.class)))
                .thenAnswer(invocation -> {
                    Teacher teacher = invocation.getArgument(0);
                    teacher.setId(1L);
                    teacher.setCreatedAt(LocalDateTime.now());
                    teacher.setUpdatedAt(LocalDateTime.now());
                    return teacher;
                });

        TeacherResponse response = teacherService.create(request);

        ArgumentCaptor<Teacher> captor =
                ArgumentCaptor.forClass(Teacher.class);

        verify(teacherRepository).saveAndFlush(captor.capture());
        verify(entityManager).refresh(captor.getValue());

        assertEquals(request.teacherCode(), response.teacherCode());
        assertEquals(request.teacherRole(), response.teacherRole());
        assertTrue(response.active());
    }

    @Test
    void shouldRejectDuplicateTeacherCode() {
        CreateTeacherRequest request = request();

        when(teacherRepository.existsByTeacherCode(request.teacherCode()))
                .thenReturn(true);

        assertThrows(
                DuplicateTeacherException.class,
                () -> teacherService.create(request)
        );

        verify(teacherRepository, never())
                .existsByPhone(any(String.class));
        verify(teacherRepository, never())
                .saveAndFlush(any(Teacher.class));
    }

    @Test
    void shouldRejectDuplicateTeacherPhone() {
        CreateTeacherRequest request = request();

        when(teacherRepository.existsByTeacherCode(request.teacherCode()))
                .thenReturn(false);
        when(teacherRepository.existsByPhone(request.phone()))
                .thenReturn(true);

        assertThrows(
                DuplicateTeacherException.class,
                () -> teacherService.create(request)
        );

        verify(teacherRepository, never())
                .saveAndFlush(any(Teacher.class));
    }

    private CreateTeacherRequest request() {
        return new CreateTeacherRequest(
                "GV001",
                "Tran Minh Anh",
                "0906000001",
                "minhanh.teacher@yoedu.vn",
                TeacherRole.TEACHER
        );
    }
}
