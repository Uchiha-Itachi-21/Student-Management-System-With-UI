package com.attendance.dto;

import lombok.*;
import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerformanceReport {
    private Long studentId;
    private String rollNo;
    private String name;
    private String branch;
    private int semester;
    private Map<String, Double> attendancePerSubject;
    private double overallAttendance;
    private boolean attendanceShortage;
    private List<SubjectMarks> marksList;
    private double overallPercentage;
}
