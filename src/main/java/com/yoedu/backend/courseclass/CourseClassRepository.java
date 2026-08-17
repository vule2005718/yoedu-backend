package com.yoedu.backend.courseclass;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Collection;

public interface CourseClassRepository
        extends JpaRepository<CourseClass, Long> {

    boolean existsByClassCode(String classCode);

    List<CourseClass> findAllByCourse_Id(Long courseId);

    long countByStatusIn(Collection<CourseClassStatus> statuses);
}
