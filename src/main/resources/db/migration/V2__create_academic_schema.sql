CREATE TABLE courses (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT,
                         course_code VARCHAR(20) NOT NULL UNIQUE,
                         name VARCHAR(100) NOT NULL,
                         description VARCHAR(500),
                         tuition_fee DECIMAL(12, 2) NOT NULL DEFAULT 0,
                         total_sessions INT NOT NULL DEFAULT 24,
                         is_active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                         updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE rooms (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       room_code VARCHAR(20) NOT NULL UNIQUE,
                       name VARCHAR(100) NOT NULL,
                       capacity INT NOT NULL DEFAULT 25,
                       description VARCHAR(255),
                       created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                       updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                       CONSTRAINT chk_room_capacity
                           CHECK (capacity > 0)
);

CREATE TABLE schedule_slots (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                slot_code VARCHAR(20) NOT NULL UNIQUE,
                                weekday TINYINT NOT NULL COMMENT '2=Monday ... 8=Sunday',
                                start_time TIME NOT NULL,
                                end_time TIME NOT NULL,
                                note VARCHAR(255),
                                created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                CONSTRAINT chk_schedule_weekday
                                    CHECK (weekday BETWEEN 2 AND 8),

                                CONSTRAINT chk_schedule_time
                                    CHECK (start_time < end_time)
);

CREATE TABLE course_classes (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                class_code VARCHAR(20) NOT NULL UNIQUE,
                                name VARCHAR(100) NOT NULL,
                                course_id BIGINT NOT NULL,
                                room_id BIGINT NOT NULL,
                                schedule_slot_id BIGINT NOT NULL,
                                main_teacher_id BIGINT NOT NULL,
                                assistant_teacher_id BIGINT,
                                start_date DATE NOT NULL,
                                end_date DATE,
                                max_students INT NOT NULL DEFAULT 25,
                                tuition_fee DECIMAL(12, 2) NOT NULL DEFAULT 0,
                                status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
                                created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                                updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                                CONSTRAINT fk_course_class_course
                                    FOREIGN KEY (course_id) REFERENCES courses(id),

                                CONSTRAINT fk_course_class_room
                                    FOREIGN KEY (room_id) REFERENCES rooms(id),

                                CONSTRAINT fk_course_class_schedule
                                    FOREIGN KEY (schedule_slot_id) REFERENCES schedule_slots(id),

                                CONSTRAINT fk_course_class_main_teacher
                                    FOREIGN KEY (main_teacher_id) REFERENCES teachers(id),

                                CONSTRAINT fk_course_class_assistant_teacher
                                    FOREIGN KEY (assistant_teacher_id) REFERENCES teachers(id),

                                CONSTRAINT chk_course_class_capacity
                                    CHECK (max_students > 0),

                                CONSTRAINT chk_course_class_dates
                                    CHECK (end_date IS NULL OR end_date >= start_date)
);

CREATE TABLE enrollments (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             student_id BIGINT NOT NULL,
                             course_class_id BIGINT NOT NULL,
                             enrolled_at DATE NOT NULL,
                             status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                             note VARCHAR(255),
                             created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
                             updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                             CONSTRAINT uq_enrollment_student_class
                                 UNIQUE (student_id, course_class_id),

                             CONSTRAINT fk_enrollment_student
                                 FOREIGN KEY (student_id) REFERENCES students(id),

                             CONSTRAINT fk_enrollment_course_class
                                 FOREIGN KEY (course_class_id) REFERENCES course_classes(id)
);

CREATE INDEX idx_course_classes_course_id
    ON course_classes(course_id);

CREATE INDEX idx_course_classes_schedule_slot_id
    ON course_classes(schedule_slot_id);

CREATE INDEX idx_course_classes_main_teacher_id
    ON course_classes(main_teacher_id);

CREATE INDEX idx_enrollments_course_class_id
    ON enrollments(course_class_id);