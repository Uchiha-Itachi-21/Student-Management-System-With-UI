package com.attendance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true)
    private String rollNo;

    @NotBlank
    private String name;

    @NotBlank
    private String email;

    @NotBlank
    private String branch;

    @Min(1) @Max(8)
    private int semester;

    private String phone;
}
