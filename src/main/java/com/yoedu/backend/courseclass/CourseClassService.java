package com.yoedu.backend.courseclass;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.course.Course;
import com.yoedu.backend.course.CourseRepository;
import com.yoedu.backend.courseclass.dto.CreateCourseClassRequest;
import com.yoedu.backend.courseclass.dto.CourseClassResponse;
import com.yoedu.backend.courseclass.dto.UpdateCourseClassStatusRequest;
import com.yoedu.backend.enrollment.EnrollmentRepository;
import com.yoedu.backend.enrollment.EnrollmentStatus;
import com.yoedu.backend.room.Room;
import com.yoedu.backend.room.RoomRepository;
import com.yoedu.backend.schedule.ScheduleSlot;
import com.yoedu.backend.schedule.ScheduleSlotRepository;
import com.yoedu.backend.teacher.Teacher;
import com.yoedu.backend.teacher.TeacherRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseClassService {

    private final CourseClassRepository courseClassRepository;
    private final CourseRepository courseRepository;
    private final RoomRepository roomRepository;
    private final ScheduleSlotRepository scheduleSlotRepository;
    private final TeacherRepository teacherRepository;
    private final EntityManager entityManager;
    private final EnrollmentRepository enrollmentRepository;

    public CourseClassService(
            CourseClassRepository courseClassRepository,
            CourseRepository courseRepository,
            RoomRepository roomRepository,
            ScheduleSlotRepository scheduleSlotRepository,
            TeacherRepository teacherRepository,
            EnrollmentRepository enrollmentRepository,
            EntityManager entityManager
    ) {
        this.courseClassRepository = courseClassRepository;
        this.courseRepository = courseRepository;
        this.roomRepository = roomRepository;
        this.scheduleSlotRepository = scheduleSlotRepository;
        this.teacherRepository = teacherRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CourseClassResponse create(
            CreateCourseClassRequest request
    ) {
        ensureClassCodeIsAvailable(request.classCode());
        validateDates(request.startDate(), request.endDate());
        validateTeachers(
                request.mainTeacherId(),
                request.assistantTeacherId()
        );

        Course course = findCourse(request.courseId());
        Room room = findRoom(request.roomId());
        ScheduleSlot scheduleSlot =
                findScheduleSlot(request.scheduleSlotId());
        Teacher mainTeacher =
                findTeacher(request.mainTeacherId());
        Teacher assistantTeacher =
                findOptionalTeacher(request.assistantTeacherId());

        validateCapacity(
                request.maxStudents(),
                room.getCapacity()
        );

        CourseClass courseClass = new CourseClass();
        courseClass.setClassCode(request.classCode());
        courseClass.setName(request.name());
        courseClass.setCourse(course);
        courseClass.setRoom(room);
        courseClass.setScheduleSlot(scheduleSlot);
        courseClass.setMainTeacher(mainTeacher);
        courseClass.setAssistantTeacher(assistantTeacher);
        courseClass.setStartDate(request.startDate());
        courseClass.setEndDate(request.endDate());
        courseClass.setMaxStudents(request.maxStudents());
        courseClass.setTuitionFee(request.tuitionFee());
        courseClass.setStatus(CourseClassStatus.OPEN);

        CourseClass savedCourseClass =
                courseClassRepository.saveAndFlush(courseClass);

        entityManager.refresh(savedCourseClass);

        return toResponse(savedCourseClass);
    }

    public CourseClassResponse getById(Long id) {
        return toResponse(findCourseClass(id));
    }

    public List<CourseClassResponse> getAll(Long courseId) {
        List<CourseClass> courseClasses;

        if (courseId == null) {
            courseClasses = courseClassRepository.findAll();
        } else {
            ensureCourseExists(courseId);
            courseClasses =
                    courseClassRepository.findAllByCourse_Id(courseId);
        }

        return courseClasses
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void validateCourseClassCanBeOpened(
            CourseClass courseClass
    ) {
        long occupiedSeats =
                enrollmentRepository.countByCourseClass_IdAndStatusIn(
                        courseClass.getId(),
                        List.of(
                                EnrollmentStatus.ACTIVE,
                                EnrollmentStatus.PAUSED
                        )
                );

        if (occupiedSeats >= courseClass.getMaxStudents()) {
            throw new ResourceConflictException(
                    "Course class is full and cannot be opened"
            );
        }
    }

    @Transactional
    public CourseClassResponse updateStatus(
            Long id,
            UpdateCourseClassStatusRequest request
    ) {
        CourseClass courseClass = findCourseClass(id);

        CourseClassStatus currentStatus = courseClass.getStatus();
        CourseClassStatus targetStatus = request.status();

        if (currentStatus == targetStatus) {
            throw new InvalidBusinessRuleException(
                    "Course class is already in status: " + targetStatus
            );
        }

        if (targetStatus == CourseClassStatus.FULL) {
            throw new InvalidBusinessRuleException(
                    "FULL status is managed automatically by the system"
            );
        }

        if (targetStatus == CourseClassStatus.OPEN) {
            validateCourseClassCanBeOpened(courseClass);
        }

        courseClass.setStatus(targetStatus);

        CourseClass savedCourseClass =
                courseClassRepository.saveAndFlush(courseClass);

        entityManager.refresh(savedCourseClass);

        return toResponse(savedCourseClass);
    }

    private void ensureClassCodeIsAvailable(String classCode) {
        if (courseClassRepository.existsByClassCode(classCode)) {
            throw new ResourceConflictException(
                    "Course class code already exists: " + classCode
            );
        }
    }

    private void validateDates(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate
    ) {
        if (endDate != null && endDate.isBefore(startDate)) {
            throw new InvalidBusinessRuleException(
                    "End date must not be before start date"
            );
        }
    }

    private void validateTeachers(
            Long mainTeacherId,
            Long assistantTeacherId
    ) {
        if (assistantTeacherId != null
                && assistantTeacherId.equals(mainTeacherId)) {
            throw new InvalidBusinessRuleException(
                    "Main teacher and assistant teacher must be different"
            );
        }
    }

    private void validateCapacity(
            Integer maxStudents,
            Integer roomCapacity
    ) {
        if (maxStudents > roomCapacity) {
            throw new InvalidBusinessRuleException(
                    "Class capacity must not exceed room capacity"
            );
        }
    }

    private Course findCourse(Long id) {
        return courseRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Course not found with id: " + id
                        )
                );
    }

    private void ensureCourseExists(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Course not found with id: " + id
            );
        }
    }

    private Room findRoom(Long id) {
        return roomRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Room not found with id: " + id
                        )
                );
    }

    private ScheduleSlot findScheduleSlot(Long id) {
        return scheduleSlotRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Schedule slot not found with id: " + id
                        )
                );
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

    private Teacher findOptionalTeacher(Long id) {
        if (id == null) {
            return null;
        }

        return findTeacher(id);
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

    private CourseClassResponse toResponse(
            CourseClass courseClass
    ) {
        Course course = courseClass.getCourse();
        Room room = courseClass.getRoom();
        ScheduleSlot scheduleSlot =
                courseClass.getScheduleSlot();
        Teacher mainTeacher =
                courseClass.getMainTeacher();
        Teacher assistantTeacher =
                courseClass.getAssistantTeacher();

        return new CourseClassResponse(
                courseClass.getId(),
                courseClass.getClassCode(),
                courseClass.getName(),

                course.getId(),
                course.getCourseCode(),
                course.getName(),

                room.getId(),
                room.getRoomCode(),

                scheduleSlot.getId(),
                scheduleSlot.getSlotCode(),

                mainTeacher.getId(),
                mainTeacher.getFullName(),

                assistantTeacher == null
                        ? null
                        : assistantTeacher.getId(),
                assistantTeacher == null
                        ? null
                        : assistantTeacher.getFullName(),

                courseClass.getStartDate(),
                courseClass.getEndDate(),
                courseClass.getMaxStudents(),
                courseClass.getTuitionFee(),
                courseClass.getStatus(),
                courseClass.getCreatedAt(),
                courseClass.getUpdatedAt()
        );
    }
}