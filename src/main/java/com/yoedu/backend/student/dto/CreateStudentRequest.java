package com.yoedu.backend.student.dto;

import com.yoedu.backend.student.StudentGender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateStudentRequest(

        @NotBlank
        @Size(max = 20)
        String studentCode,

        @NotBlank
        @Size(max = 100)
        String fullName,

        @Past
        LocalDate dateOfBirth,

        @NotNull
        StudentGender gender,

        @Size(max = 30)
        String gradeLevel,

        @Size(max = 100)
        String schoolName,

        @Size(max = 20)
        String phone,

        Long parentId,

        @DecimalMin("0.0")
        @DecimalMax("10.0")
        BigDecimal latestScore,

        @Size(max = 500)
        String note
) {
}