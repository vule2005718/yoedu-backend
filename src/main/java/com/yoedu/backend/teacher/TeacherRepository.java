package com.yoedu.backend.teacher;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository
        extends JpaRepository<Teacher, Long> {

    boolean existsByTeacherCode(String teacherCode);

    boolean existsByPhone(String phone);
}