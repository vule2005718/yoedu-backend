package com.yoedu.backend.enrollment;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.courseclass.CourseClass;
import com.yoedu.backend.courseclass.CourseClassRepository;
import com.yoedu.backend.courseclass.CourseClassStatus;
import com.yoedu.backend.enrollment.dto.CreateEnrollmentRequest;
import com.yoedu.backend.enrollment.dto.EnrollmentResponse;
import com.yoedu.backend.enrollment.dto.UpdateEnrollmentStatusRequest;
import com.yoedu.backend.student.Student;
import com.yoedu.backend.student.StudentRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseClassRepository courseClassRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void shouldEnrollStudentAndMarkClassFull() {
        CreateEnrollmentRequest request = request();
        Student student = student();
        CourseClass courseClass = courseClass(1);

        when(enrollmentRepository
                .existsByStudent_IdAndCourseClass_Id(
                        request.studentId(),
                        request.courseClassId()
                )).thenReturn(false);

        when(studentRepository.findById(request.studentId()))
                .thenReturn(Optional.of(student));

        when(courseClassRepository.findById(
                request.courseClassId()
        )).thenReturn(Optional.of(courseClass));

        when(enrollmentRepository
                .countByCourseClass_IdAndStatusIn(
                        anyLong(),
                        any(Collection.class)
                )).thenReturn(0L);

        when(enrollmentRepository.saveAndFlush(
                any(Enrollment.class)
        )).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(1L);
            enrollment.setCreatedAt(LocalDateTime.now());
            enrollment.setUpdatedAt(LocalDateTime.now());
            return enrollment;
        });

        EnrollmentResponse response =
                enrollmentService.create(request);

        assertEquals(1L, response.id());
        assertEquals(student.getId(), response.studentId());
        assertEquals(courseClass.getId(), response.courseClassId());
        assertEquals(EnrollmentStatus.ACTIVE, response.status());
        assertEquals(CourseClassStatus.FULL,
                courseClass.getStatus());

        verify(enrollmentRepository)
                .saveAndFlush(any(Enrollment.class));
        verify(entityManager)
                .refresh(any(Enrollment.class));
    }

    @Test
    void shouldRejectDuplicateEnrollment() {
        CreateEnrollmentRequest request = request();

        when(enrollmentRepository
                .existsByStudent_IdAndCourseClass_Id(
                        request.studentId(),
                        request.courseClassId()
                )).thenReturn(true);

        assertThrows(
                ResourceConflictException.class,
                () -> enrollmentService.create(request)
        );

        verify(studentRepository, never())
                .findById(anyLong());

        verify(enrollmentRepository, never())
                .saveAndFlush(any(Enrollment.class));
    }

    @Test
    void shouldRejectEnrollmentWhenClassIsFull() {
        CreateEnrollmentRequest request = request();
        CourseClass courseClass = courseClass(1);

        when(enrollmentRepository
                .existsByStudent_IdAndCourseClass_Id(
                        request.studentId(),
                        request.courseClassId()
                )).thenReturn(false);

        when(studentRepository.findById(request.studentId()))
                .thenReturn(Optional.of(student()));

        when(courseClassRepository.findById(
                request.courseClassId()
        )).thenReturn(Optional.of(courseClass));

        when(enrollmentRepository
                .countByCourseClass_IdAndStatusIn(
                        anyLong(),
                        any(Collection.class)
                )).thenReturn(1L);

        assertThrows(
                ResourceConflictException.class,
                () -> enrollmentService.create(request)
        );

        verify(enrollmentRepository, never())
                .saveAndFlush(any(Enrollment.class));
    }

    private CreateEnrollmentRequest request() {
        return new CreateEnrollmentRequest(
                1L,
                1L,
                LocalDate.of(2026, 8, 1),
                "Hoc sinh ghi danh"
        );
    }

    private Student student() {
        Student student = new Student();
        student.setId(1L);
        student.setStudentCode("HS001");
        student.setFullName("Nguyen Minh An");
        return student;
    }

    private CourseClass courseClass(Integer maxStudents) {
        CourseClass courseClass = new CourseClass();
        courseClass.setId(1L);
        courseClass.setClassCode("TOAN8-A");
        courseClass.setName("Toan lop 8A");
        courseClass.setMaxStudents(maxStudents);
        courseClass.setStatus(CourseClassStatus.OPEN);
        return courseClass;
    }

    private Enrollment enrollment(
            EnrollmentStatus status,
            CourseClassStatus classStatus
    ) {
        CourseClass courseClass = courseClass(2);
        courseClass.setStatus(classStatus);

        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setStudent(student());
        enrollment.setCourseClass(courseClass);
        enrollment.setEnrolledAt(
                LocalDate.of(2026, 8, 1)
        );
        enrollment.setStatus(status);
        enrollment.setNote("Ghi danh ban dau");
        enrollment.setCreatedAt(
                LocalDateTime.of(2026, 8, 1, 8, 0)
        );
        enrollment.setUpdatedAt(
                LocalDateTime.of(2026, 8, 1, 8, 0)
        );

        return enrollment;
    }

    @Test
    void shouldPauseActiveEnrollment() {
        Enrollment enrollment = enrollment(
                EnrollmentStatus.ACTIVE,
                CourseClassStatus.FULL
        );

        UpdateEnrollmentStatusRequest request =
                new UpdateEnrollmentStatusRequest(
                        EnrollmentStatus.PAUSED,
                        "Bao luu mot thang"
                );

        when(enrollmentRepository.findById(1L))
                .thenReturn(Optional.of(enrollment));

        when(enrollmentRepository.saveAndFlush(
                any(Enrollment.class)
        )).thenAnswer(invocation ->
                invocation.getArgument(0)
        );

        EnrollmentResponse response =
                enrollmentService.updateStatus(1L, request);

        assertEquals(
                EnrollmentStatus.PAUSED,
                response.status()
        );

        assertEquals(
                "Bao luu mot thang",
                response.note()
        );

        assertEquals(
                CourseClassStatus.FULL,
                enrollment.getCourseClass().getStatus()
        );

        verify(enrollmentRepository)
                .saveAndFlush(enrollment);

        verify(entityManager)
                .refresh(enrollment);
    }

    @Test
    void shouldDropEnrollmentAndReopenFullClass() {
        Enrollment enrollment = enrollment(
                EnrollmentStatus.ACTIVE,
                CourseClassStatus.FULL
        );

        UpdateEnrollmentStatusRequest request =
                new UpdateEnrollmentStatusRequest(
                        EnrollmentStatus.DROPPED,
                        "Hoc sinh nghi hoc"
                );

        when(enrollmentRepository.findById(1L))
                .thenReturn(Optional.of(enrollment));

        when(enrollmentRepository.saveAndFlush(
                any(Enrollment.class)
        )).thenAnswer(invocation ->
                invocation.getArgument(0)
        );

        EnrollmentResponse response =
                enrollmentService.updateStatus(1L, request);

        assertEquals(
                EnrollmentStatus.DROPPED,
                response.status()
        );

        assertEquals(
                CourseClassStatus.OPEN,
                enrollment.getCourseClass().getStatus()
        );

        verify(enrollmentRepository)
                .saveAndFlush(enrollment);

        verify(entityManager)
                .refresh(enrollment);
    }

    @Test
    void shouldRejectTransitionFromCompletedToActive() {
        Enrollment enrollment = enrollment(
                EnrollmentStatus.COMPLETED,
                CourseClassStatus.CLOSED
        );

        UpdateEnrollmentStatusRequest request =
                new UpdateEnrollmentStatusRequest(
                        EnrollmentStatus.ACTIVE,
                        "Thu mo lai ghi danh"
                );

        when(enrollmentRepository.findById(1L))
                .thenReturn(Optional.of(enrollment));

        assertThrows(
                InvalidBusinessRuleException.class,
                () -> enrollmentService.updateStatus(
                        1L,
                        request
                )
        );

        assertEquals(
                EnrollmentStatus.COMPLETED,
                enrollment.getStatus()
        );

        verify(enrollmentRepository, never())
                .saveAndFlush(any(Enrollment.class));
    }
}