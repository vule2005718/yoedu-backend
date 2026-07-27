package com.yoedu.backend.enrollment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndCourseClass_Id(
            Long studentId,
            Long courseClassId
    );

    long countByCourseClass_IdAndStatusIn(
            Long courseClassId,
            Collection<EnrollmentStatus> statuses
    );

    List<Enrollment> findAllByCourseClass_Id(
            Long courseClassId
    );

    List<Enrollment> findAllByStudent_Id(
            Long studentId
    );
}