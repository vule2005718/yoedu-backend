package com.yoedu.backend.course;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository
        extends JpaRepository<Course, Long> {

    boolean existsByCourseCode(String courseCode);
}