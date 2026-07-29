package com.yoedu.backend.courseclass;

import com.yoedu.backend.common.error.InvalidBusinessRuleException;
import com.yoedu.backend.common.error.ResourceConflictException;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseClassServiceTest {

    @Mock
    private CourseClassRepository courseClassRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ScheduleSlotRepository scheduleSlotRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private EntityManager entityManager;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private CourseClassService courseClassService;

    @Test
    void shouldCreateCourseClass() {
        CreateCourseClassRequest request = request(20);

        Course course = course();
        Room room = room(25);
        ScheduleSlot scheduleSlot = scheduleSlot();
        Teacher mainTeacher = teacher();

        when(courseClassRepository.existsByClassCode(
                request.classCode()
        )).thenReturn(false);

        when(courseRepository.findById(request.courseId()))
                .thenReturn(Optional.of(course));

        when(roomRepository.findById(request.roomId()))
                .thenReturn(Optional.of(room));

        when(scheduleSlotRepository.findById(
                request.scheduleSlotId()
        )).thenReturn(Optional.of(scheduleSlot));

        when(teacherRepository.findById(
                request.mainTeacherId()
        )).thenReturn(Optional.of(mainTeacher));

        when(courseClassRepository.saveAndFlush(
                any(CourseClass.class)
        )).thenAnswer(invocation -> {
            CourseClass courseClass = invocation.getArgument(0);
            courseClass.setId(1L);
            courseClass.setCreatedAt(LocalDateTime.now());
            courseClass.setUpdatedAt(LocalDateTime.now());
            return courseClass;
        });

        CourseClassResponse response =
                courseClassService.create(request);

        assertEquals(1L, response.id());
        assertEquals(request.classCode(), response.classCode());
        assertEquals(course.getId(), response.courseId());
        assertEquals(room.getId(), response.roomId());
        assertEquals(mainTeacher.getId(), response.mainTeacherId());
        assertEquals(CourseClassStatus.OPEN, response.status());

        verify(courseClassRepository)
                .saveAndFlush(any(CourseClass.class));
        verify(entityManager)
                .refresh(any(CourseClass.class));
    }

    @Test
    void shouldRejectCapacityGreaterThanRoomCapacity() {
        CreateCourseClassRequest request = request(30);

        when(courseClassRepository.existsByClassCode(
                request.classCode()
        )).thenReturn(false);

        when(courseRepository.findById(request.courseId()))
                .thenReturn(Optional.of(course()));

        when(roomRepository.findById(request.roomId()))
                .thenReturn(Optional.of(room(25)));

        when(scheduleSlotRepository.findById(
                request.scheduleSlotId()
        )).thenReturn(Optional.of(scheduleSlot()));

        when(teacherRepository.findById(
                request.mainTeacherId()
        )).thenReturn(Optional.of(teacher()));

        assertThrows(
                InvalidBusinessRuleException.class,
                () -> courseClassService.create(request)
        );

        verify(courseClassRepository, never())
                .saveAndFlush(any(CourseClass.class));
    }

    private CreateCourseClassRequest request(
            Integer maxStudents
    ) {
        return new CreateCourseClassRequest(
                "TOAN8-A",
                "Toan lop 8A",
                1L,
                1L,
                1L,
                1L,
                null,
                LocalDate.of(2026, 8, 1),
                LocalDate.of(2026, 11, 30),
                maxStudents,
                new BigDecimal("2000000.00")
        );
    }

    private Course course() {
        Course course = new Course();
        course.setId(1L);
        course.setCourseCode("TOAN8");
        course.setName("Toan lop 8");
        return course;
    }

    private Room room(Integer capacity) {
        Room room = new Room();
        room.setId(1L);
        room.setRoomCode("P101");
        room.setName("Phong 101");
        room.setCapacity(capacity);
        return room;
    }

    private ScheduleSlot scheduleSlot() {
        ScheduleSlot scheduleSlot = new ScheduleSlot();
        scheduleSlot.setId(1L);
        scheduleSlot.setSlotCode("MON-EVENING");
        scheduleSlot.setWeekday((byte) 2);
        scheduleSlot.setStartTime(LocalTime.of(18, 0));
        scheduleSlot.setEndTime(LocalTime.of(19, 30));
        return scheduleSlot;
    }

    private Teacher teacher() {
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setTeacherCode("GV001");
        teacher.setFullName("Tran Minh Anh");
        return teacher;
    }

    @Test
    void shouldCloseOpenCourseClass() {
        CourseClass courseClass =
                courseClass(CourseClassStatus.OPEN, 2);

        when(courseClassRepository.findById(1L))
                .thenReturn(Optional.of(courseClass));

        when(courseClassRepository.saveAndFlush(courseClass))
                .thenReturn(courseClass);

        CourseClassResponse response =
                courseClassService.updateStatus(
                        1L,
                        new UpdateCourseClassStatusRequest(
                                CourseClassStatus.CLOSED
                        )
                );

        assertEquals(CourseClassStatus.CLOSED, response.status());

        verify(courseClassRepository).saveAndFlush(courseClass);
        verify(entityManager).refresh(courseClass);
    }

    @Test
    void shouldOpenClosedCourseClassWhenSeatsAreAvailable() {
        CourseClass courseClass =
                courseClass(CourseClassStatus.CLOSED, 2);

        when(courseClassRepository.findById(1L))
                .thenReturn(Optional.of(courseClass));

        when(enrollmentRepository
                .countByCourseClass_IdAndStatusIn(
                        1L,
                        List.of(
                                EnrollmentStatus.ACTIVE,
                                EnrollmentStatus.PAUSED
                        )
                ))
                .thenReturn(1L);

        when(courseClassRepository.saveAndFlush(courseClass))
                .thenReturn(courseClass);

        CourseClassResponse response =
                courseClassService.updateStatus(
                        1L,
                        new UpdateCourseClassStatusRequest(
                                CourseClassStatus.OPEN
                        )
                );

        assertEquals(CourseClassStatus.OPEN, response.status());

        verify(courseClassRepository).saveAndFlush(courseClass);
    }

    @Test
    void shouldRejectOpeningCourseClassWhenNoSeatsAreAvailable() {
        CourseClass courseClass =
                courseClass(CourseClassStatus.CLOSED, 2);

        when(courseClassRepository.findById(1L))
                .thenReturn(Optional.of(courseClass));

        when(enrollmentRepository
                .countByCourseClass_IdAndStatusIn(
                        1L,
                        List.of(
                                EnrollmentStatus.ACTIVE,
                                EnrollmentStatus.PAUSED
                        )
                ))
                .thenReturn(2L);

        assertThrows(
                ResourceConflictException.class,
                () -> courseClassService.updateStatus(
                        1L,
                        new UpdateCourseClassStatusRequest(
                                CourseClassStatus.OPEN
                        )
                )
        );

        verify(courseClassRepository, never())
                .saveAndFlush(any(CourseClass.class));
    }

    @Test
    void shouldRejectManuallySettingCourseClassToFull() {
        CourseClass courseClass =
                courseClass(CourseClassStatus.OPEN, 2);

        when(courseClassRepository.findById(1L))
                .thenReturn(Optional.of(courseClass));

        assertThrows(
                InvalidBusinessRuleException.class,
                () -> courseClassService.updateStatus(
                        1L,
                        new UpdateCourseClassStatusRequest(
                                CourseClassStatus.FULL
                        )
                )
        );

        verify(courseClassRepository, never())
                .saveAndFlush(any(CourseClass.class));
    }

    private CourseClass courseClass(
            CourseClassStatus status,
            Integer maxStudents
    ) {
        CourseClass courseClass = new CourseClass();

        courseClass.setId(1L);
        courseClass.setClassCode("TOAN8-A");
        courseClass.setName("Toan lop 8A");
        courseClass.setCourse(course());
        courseClass.setRoom(room(25));
        courseClass.setScheduleSlot(scheduleSlot());
        courseClass.setMainTeacher(teacher());
        courseClass.setAssistantTeacher(null);
        courseClass.setStartDate(LocalDate.of(2026, 8, 1));
        courseClass.setEndDate(LocalDate.of(2026, 11, 30));
        courseClass.setMaxStudents(maxStudents);
        courseClass.setTuitionFee(
                new BigDecimal("2000000.00")
        );
        courseClass.setStatus(status);
        courseClass.setCreatedAt(LocalDateTime.now());
        courseClass.setUpdatedAt(LocalDateTime.now());

        return courseClass;
    }
}