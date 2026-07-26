package com.yoedu.backend.student;

import com.yoedu.backend.parent.Parent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "student_code",
            nullable = false,
            unique = true,
            length = 20
    )
    private String studentCode;

    @Column(
            name = "full_name",
            nullable = false,
            length = 100
    )
    private String fullName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "gender",
            nullable = false,
            length = 10
    )
    private StudentGender gender = StudentGender.OTHER;

    @Column(
            name = "grade_level",
            length = 30
    )
    private String gradeLevel;

    @Column(
            name = "school_name",
            length = 100
    )
    private String schoolName;

    @Column(
            name = "phone",
            length = 20
    )
    private String phone;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = true
    )
    @JoinColumn(
            name = "parent_id",
            foreignKey = @ForeignKey(name = "fk_students_parent")
    )
    private Parent parent;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private StudentStatus status = StudentStatus.ACTIVE;

    @Column(
            name = "latest_score",
            precision = 5,
            scale = 2
    )
    private BigDecimal latestScore;

    @Column(
            name = "note",
            length = 500
    )
    private String note;

    @Column(
            name = "created_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
            name = "updated_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime updatedAt;
}