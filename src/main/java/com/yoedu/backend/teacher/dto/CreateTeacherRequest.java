package com.yoedu.backend.teacher.dto;

import com.yoedu.backend.teacher.TeacherRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTeacherRequest(

        @NotBlank
        @Size(max = 20)
        String teacherCode,

        @NotBlank
        @Size(max = 100)
        String fullName,

        @NotBlank
        @Size(max = 20)
        String phone,

        @Email
        @Size(max = 100)
        String email,

        @NotNull
        TeacherRole teacherRole
) {
}