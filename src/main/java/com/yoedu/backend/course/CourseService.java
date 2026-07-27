package com.yoedu.backend.course;

import com.yoedu.backend.common.error.ResourceConflictException;
import com.yoedu.backend.common.error.ResourceNotFoundException;
import com.yoedu.backend.course.dto.CreateCourseRequest;
import com.yoedu.backend.course.dto.CourseResponse;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CourseService {

    private final CourseRepository courseRepository;
    private final EntityManager entityManager;

    public CourseService(
            CourseRepository courseRepository,
            EntityManager entityManager
    ) {
        this.courseRepository = courseRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public CourseResponse create(CreateCourseRequest request) {
        if (courseRepository.existsByCourseCode(
                request.courseCode()
        )) {
            throw new ResourceConflictException(
                    "Course code already exists: "
                            + request.courseCode()
            );
        }

        Course course = new Course();
        course.setCourseCode(request.courseCode());
        course.setName(request.name());
        course.setDescription(request.description());
        course.setTuitionFee(request.tuitionFee());
        course.setTotalSessions(request.totalSessions());
        course.setActive(true);

        Course savedCourse =
                courseRepository.saveAndFlush(course);

        entityManager.refresh(savedCourse);

        return toResponse(savedCourse);
    }

    public CourseResponse getById(Long id) {
        return toResponse(findCourse(id));
    }

    public List<CourseResponse> getAll() {
        return courseRepository
                .findAll()
                .stream()
                .map(this::toResponse)
                .toList();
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

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getTuitionFee(),
                course.getTotalSessions(),
                course.isActive(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}