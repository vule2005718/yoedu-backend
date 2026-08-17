package com.yoedu.backend.attendance;

import com.yoedu.backend.attendance.dto.AttendanceResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {
    @Mapping(target = "enrollmentId", source = "enrollment.id")
    @Mapping(target = "studentId", source = "enrollment.student.id")
    @Mapping(target = "studentCode", source = "enrollment.student.studentCode")
    @Mapping(target = "studentName", source = "enrollment.student.fullName")
    @Mapping(target = "courseClassId", source = "enrollment.courseClass.id")
    @Mapping(target = "courseClassCode", source = "enrollment.courseClass.classCode")
    AttendanceResponse toResponse(AttendanceRecord attendanceRecord);
}
