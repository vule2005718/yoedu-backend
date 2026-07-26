package com.yoedu.backend.student;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    boolean existsByStudentCode(String studentCode);

    List<Student> findAllByParent_Id(Long parentId);
}