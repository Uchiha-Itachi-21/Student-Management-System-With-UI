package com.attendance.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubjectMarks {
    private String subject;
    private String examType;
    private double marksObtained;
    private double maxMarks;
    private double percentage;
}
