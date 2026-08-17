package com.yoedu.backend.attendance;

import com.yoedu.backend.attendance.dto.AttendanceResponse;
import com.yoedu.backend.attendance.dto.MarkAttendanceRequest;
import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.enrollment.Enrollment;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceMapper attendanceMapper;
    private final EntityManager entityManager;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             EnrollmentRepository enrollmentRepository,
                             AttendanceMapper attendanceMapper,
                             EntityManager entityManager) {
        this.attendanceRepository = attendanceRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceMapper = attendanceMapper;
        this.entityManager = entityManager;
    }

    @Transactional
    public AttendanceResponse mark(MarkAttendanceRequest request) {
        Enrollment enrollment = enrollmentRepository.findById(request.enrollmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Enrollment not found with id: " + request.enrollmentId()));

        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new InvalidBusinessRuleException("Cannot mark attendance for a dropped enrollment");
        }
        if (attendanceRepository.existsByEnrollment_IdAndAttendanceDate(
                enrollment.getId(), request.attendanceDate())) {
            throw new ResourceConflictException("Attendance has already been recorded for this date");
        }

        LocalDate startDate = enrollment.getCourseClass().getStartDate();
        LocalDate endDate = enrollment.getCourseClass().getEndDate();
        if (request.attendanceDate().isBefore(startDate)
                || (endDate != null && request.attendanceDate().isAfter(endDate))) {
            throw new InvalidBusinessRuleException("Attendance date must be within the course class period");
        }

        AttendanceRecord record = new AttendanceRecord();
        record.setEnrollment(enrollment);
        record.setAttendanceDate(request.attendanceDate());
        record.setStatus(request.status());
        record.setNote(request.note());

        AttendanceRecord saved = attendanceRepository.saveAndFlush(record);
        entityManager.refresh(saved);
        return attendanceMapper.toResponse(saved);
    }

    public List<AttendanceResponse> getAll(Long courseClassId, Long studentId, LocalDate date) {
        if (courseClassId != null && studentId != null) {
            throw new InvalidBusinessRuleException("Use either courseClassId or studentId, not both");
        }
        List<AttendanceRecord> records;
        if (courseClassId != null && date != null) {
            records = attendanceRepository.findAllByEnrollment_CourseClass_IdAndAttendanceDate(courseClassId, date);
        } else if (studentId != null) {
            records = attendanceRepository.findAllByEnrollment_Student_Id(studentId);
        } else if (courseClassId == null && date == null) {
            records = attendanceRepository.findAll();
        } else {
            throw new InvalidBusinessRuleException("date requires courseClassId");
        }
        return records.stream().map(attendanceMapper::toResponse).toList();
    }
}
