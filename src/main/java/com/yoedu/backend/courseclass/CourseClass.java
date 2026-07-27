package com.yoedu.backend.courseclass;

import com.yoedu.backend.course.Course;
import com.yoedu.backend.room.Room;
import com.yoedu.backend.schedule.ScheduleSlot;
import com.yoedu.backend.teacher.Teacher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "course_classes")
@Getter
@Setter
@NoArgsConstructor
public class CourseClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "class_code",
            nullable = false,
            unique = true,
            length = 20
    )
    private String classCode;

    @Column(
            name = "name",
            nullable = false,
            length = 100
    )
    private String name;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "course_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_course_class_course"
            )
    )
    private Course course;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "room_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_course_class_room"
            )
    )
    private Room room;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "schedule_slot_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_course_class_schedule"
            )
    )
    private ScheduleSlot scheduleSlot;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false
    )
    @JoinColumn(
            name = "main_teacher_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_course_class_main_teacher"
            )
    )
    private Teacher mainTeacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "assistant_teacher_id",
            foreignKey = @ForeignKey(
                    name = "fk_course_class_assistant_teacher"
            )
    )
    private Teacher assistantTeacher;

    @Column(
            name = "start_date",
            nullable = false
    )
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(
            name = "max_students",
            nullable = false
    )
    private Integer maxStudents = 25;

    @Column(
            name = "tuition_fee",
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal tuitionFee = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private CourseClassStatus status = CourseClassStatus.OPEN;

    @Column(
            name = "created_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
            name = "updated_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime updatedAt;
}