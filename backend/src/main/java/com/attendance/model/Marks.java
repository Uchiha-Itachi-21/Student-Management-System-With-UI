package com.attendance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "marks", uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject", "exam_type"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotBlank
    private String subject;

    @NotBlank
    @Column(name = "exam_type")
    private String examType; // MST1, MST2, ASSIGNMENT, FINAL

    @DecimalMin("0.0") @DecimalMax("100.0")
    private double marksObtained;

    @DecimalMin("1.0")
    private double maxMarks;
}
