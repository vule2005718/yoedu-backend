package com.yoedu.backend.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    boolean existsByEnrollment_IdAndAttendanceDate(Long enrollmentId, LocalDate attendanceDate);
    List<AttendanceRecord> findAllByEnrollment_CourseClass_IdAndAttendanceDate(Long courseClassId, LocalDate date);
    List<AttendanceRecord> findAllByEnrollment_Student_Id(Long studentId);
}
