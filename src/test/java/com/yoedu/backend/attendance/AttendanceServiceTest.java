package com.yoedu.backend.attendance;

import com.yoedu.backend.attendance.dto.MarkAttendanceRequest;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.courseclass.CourseClass;
import com.yoedu.backend.enrollment.Enrollment;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {
    @Mock AttendanceRepository attendanceRepository;
    @Mock EnrollmentRepository enrollmentRepository;
    @Mock AttendanceMapper attendanceMapper;
    @Mock EntityManager entityManager;

    @Test
    void shouldRejectDuplicateAttendanceForSameDate() {
        AttendanceService service = new AttendanceService(
                attendanceRepository, enrollmentRepository, attendanceMapper, entityManager);
        Enrollment enrollment = enrollment();
        LocalDate date = LocalDate.of(2026, 8, 10);
        when(enrollmentRepository.findById(1L)).thenReturn(Optional.of(enrollment));
        when(attendanceRepository.existsByEnrollment_IdAndAttendanceDate(1L, date)).thenReturn(true);

        assertThrows(ResourceConflictException.class,
                () -> service.mark(new MarkAttendanceRequest(1L, date, AttendanceStatus.PRESENT, null)));

        verify(attendanceRepository, never()).saveAndFlush(org.mockito.ArgumentMatchers.any());
    }

    private Enrollment enrollment() {
        CourseClass courseClass = new CourseClass();
        courseClass.setStartDate(LocalDate.of(2026, 8, 1));
        courseClass.setEndDate(LocalDate.of(2026, 11, 30));
        Enrollment enrollment = new Enrollment();
        enrollment.setId(1L);
        enrollment.setCourseClass(courseClass);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        return enrollment;
    }
}
