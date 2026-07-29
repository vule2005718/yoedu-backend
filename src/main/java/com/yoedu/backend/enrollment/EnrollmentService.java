package com.yoedu.backend.enrollment;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.courseclass.CourseClass;
import com.yoedu.backend.courseclass.CourseClassRepository;
import com.yoedu.backend.courseclass.CourseClassStatus;
import com.yoedu.backend.enrollment.dto.CreateEnrollmentRequest;
import com.yoedu.backend.enrollment.dto.EnrollmentResponse;
import com.yoedu.backend.enrollment.dto.UpdateEnrollmentStatusRequest;
import com.yoedu.backend.student.Student;
import com.yoedu.backend.student.StudentRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EnrollmentService {

    private static final List<EnrollmentStatus> OCCUPYING_STATUSES =
            List.of(
                    EnrollmentStatus.ACTIVE,
                    EnrollmentStatus.PAUSED
            );

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseClassRepository courseClassRepository;
    private final EntityManager entityManager;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            CourseClassRepository courseClassRepository,
            EntityManager entityManager
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseClassRepository = courseClassRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public EnrollmentResponse create(
            CreateEnrollmentRequest request
    ) {
        ensureNotAlreadyEnrolled(
                request.studentId(),
                request.courseClassId()
        );

        Student student = findStudent(request.studentId());
        CourseClass courseClass =
                findCourseClass(request.courseClassId());

        ensureClassAcceptsEnrollment(courseClass);

        long occupiedSeats =
                enrollmentRepository
                        .countByCourseClass_IdAndStatusIn(
                                courseClass.getId(),
                                OCCUPYING_STATUSES
                        );

        ensureCapacityAvailable(courseClass, occupiedSeats);

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourseClass(courseClass);
        enrollment.setEnrolledAt(request.enrolledAt());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setNote(request.note());

        Enrollment savedEnrollment =
                enrollmentRepository.saveAndFlush(enrollment);

        entityManager.refresh(savedEnrollment);

        updateClassStatusWhenFull(
                courseClass,
                occupiedSeats + 1
        );

        return toResponse(savedEnrollment);
    }

    public EnrollmentResponse getById(Long id) {
        return toResponse(findEnrollment(id));
    }

    public List<EnrollmentResponse> getAll(
            Long courseClassId,
            Long studentId
    ) {
        if (courseClassId != null && studentId != null) {
            throw new InvalidBusinessRuleException(
                    "Use either courseClassId or studentId, not both"
            );
        }

        List<Enrollment> enrollments;

        if (courseClassId != null) {
            ensureCourseClassExists(courseClassId);
            enrollments =
                    enrollmentRepository
                            .findAllByCourseClass_Id(courseClassId);
        } else if (studentId != null) {
            ensureStudentExists(studentId);
            enrollments =
                    enrollmentRepository
                            .findAllByStudent_Id(studentId);
        } else {
            enrollments = enrollmentRepository.findAll();
        }

        return enrollments
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EnrollmentResponse updateStatus(
            Long id,
            UpdateEnrollmentStatusRequest request
    ) {
        Enrollment enrollment = findEnrollment(id);

        EnrollmentStatus currentStatus = enrollment.getStatus();
        EnrollmentStatus targetStatus = request.status();

        validateStatusTransition(currentStatus, targetStatus);

        enrollment.setStatus(targetStatus);
        enrollment.setNote(request.note());

        reopenClassWhenSeatIsReleased(
                enrollment.getCourseClass(),
                currentStatus,
                targetStatus
        );

        Enrollment savedEnrollment =
                enrollmentRepository.saveAndFlush(enrollment);

        entityManager.refresh(savedEnrollment);

        return toResponse(savedEnrollment);
    }

    private void validateStatusTransition(
            EnrollmentStatus currentStatus,
            EnrollmentStatus targetStatus
    ) {
        if (currentStatus == targetStatus) {
            throw new InvalidBusinessRuleException(
                    "Enrollment already has status: " + targetStatus
            );
        }

        boolean allowed = switch (currentStatus) {
            case ACTIVE ->
                    targetStatus == EnrollmentStatus.PAUSED
                            || targetStatus == EnrollmentStatus.DROPPED
                            || targetStatus == EnrollmentStatus.COMPLETED;

            case PAUSED ->
                    targetStatus == EnrollmentStatus.ACTIVE
                            || targetStatus == EnrollmentStatus.DROPPED
                            || targetStatus == EnrollmentStatus.COMPLETED;

            case DROPPED, COMPLETED -> false;
        };

        if (!allowed) {
            throw new InvalidBusinessRuleException(
                    "Cannot change enrollment status from "
                            + currentStatus
                            + " to "
                            + targetStatus
            );
        }
    }

    private void reopenClassWhenSeatIsReleased(
            CourseClass courseClass,
            EnrollmentStatus currentStatus,
            EnrollmentStatus targetStatus
    ) {
        boolean wasOccupying =
                OCCUPYING_STATUSES.contains(currentStatus);

        boolean stillOccupying =
                OCCUPYING_STATUSES.contains(targetStatus);

        if (wasOccupying
                && !stillOccupying
                && courseClass.getStatus() == CourseClassStatus.FULL) {
            courseClass.setStatus(CourseClassStatus.OPEN);
        }
    }

    private void ensureNotAlreadyEnrolled(
            Long studentId,
            Long courseClassId
    ) {
        if (enrollmentRepository
                .existsByStudent_IdAndCourseClass_Id(
                        studentId,
                        courseClassId
                )) {
            throw new ResourceConflictException(
                    "Student is already enrolled in this class"
            );
        }
    }

    private void ensureClassAcceptsEnrollment(
            CourseClass courseClass
    ) {
        if (courseClass.getStatus() == CourseClassStatus.CLOSED) {
            throw new ResourceConflictException(
                    "Course class is closed"
            );
        }

        if (courseClass.getStatus() == CourseClassStatus.FULL) {
            throw new ResourceConflictException(
                    "Course class is full"
            );
        }
    }

    private void ensureCapacityAvailable(
            CourseClass courseClass,
            long occupiedSeats
    ) {
        if (occupiedSeats >= courseClass.getMaxStudents()) {
            throw new ResourceConflictException(
                    "Course class has reached its capacity"
            );
        }
    }

    private void updateClassStatusWhenFull(
            CourseClass courseClass,
            long occupiedSeatsAfterEnrollment
    ) {
        if (occupiedSeatsAfterEnrollment
                >= courseClass.getMaxStudents()) {
            courseClass.setStatus(CourseClassStatus.FULL);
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

    private void ensureStudentExists(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Student not found with id: " + id
            );
        }
    }

    private CourseClass findCourseClass(Long id) {
        return courseClassRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course class not found with id: " + id
                        )
                );
    }

    private void ensureCourseClassExists(Long id) {
        if (!courseClassRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Course class not found with id: " + id
            );
        }
    }

    private Enrollment findEnrollment(Long id) {
        return enrollmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Enrollment not found with id: " + id
                        )
                );
    }

    private EnrollmentResponse toResponse(
            Enrollment enrollment
    ) {
        Student student = enrollment.getStudent();
        CourseClass courseClass =
                enrollment.getCourseClass();

        return new EnrollmentResponse(
                enrollment.getId(),

                student.getId(),
                student.getStudentCode(),
                student.getFullName(),

                courseClass.getId(),
                courseClass.getClassCode(),
                courseClass.getName(),

                enrollment.getEnrolledAt(),
                enrollment.getStatus(),
                enrollment.getNote(),
                enrollment.getCreatedAt(),
                enrollment.getUpdatedAt()
        );
    }
}