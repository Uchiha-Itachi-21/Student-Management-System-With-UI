package com.attendance.service;

import com.attendance.dto.*;
import com.attendance.exception.ResourceNotFoundException;
import com.attendance.model.Marks;
import com.attendance.model.Student;
import com.attendance.repository.MarksRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MarksService {

    private final MarksRepository repo;
    private final StudentService studentService;
    private final AttendanceService attendanceService;

    public Marks save(Long studentId, Marks marks) {
        Student student = studentService.getById(studentId);
        if (marks.getMarksObtained() > marks.getMaxMarks())
            throw new IllegalArgumentException("Marks obtained cannot exceed max marks");
        marks.setStudent(student);
        return repo.save(marks);
    }

    public Marks update(Long id, Marks updated) {
        Marks existing = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record not found: " + id));
        if (updated.getMarksObtained() > updated.getMaxMarks())
            throw new IllegalArgumentException("Marks obtained cannot exceed max marks");
        updated.setId(id);
        updated.setStudent(existing.getStudent());
        return repo.save(updated);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Marks record not found: " + id);
        repo.deleteById(id);
    }

    public List<Marks> getByStudent(Long studentId) {
        return repo.findByStudentId(studentId);
    }

    public PerformanceReport generateReport(Long studentId) {
        Student student = studentService.getById(studentId);
        Map<String, Double> attendance = attendanceService.getAttendancePercentage(studentId);
        double overall = attendance.isEmpty() ? 0 :
                attendance.values().stream().mapToDouble(Double::doubleValue).average().orElse(0);

        List<Marks> marksList = repo.findByStudentId(studentId);
        List<SubjectMarks> subjectMarksList = marksList.stream().map(m ->
                new SubjectMarks(m.getSubject(), m.getExamType(), m.getMarksObtained(),
                        m.getMaxMarks(), m.getMaxMarks() == 0 ? 0 : (m.getMarksObtained() * 100.0 / m.getMaxMarks()))
        ).collect(Collectors.toList());

        double overallPct = marksList.isEmpty() ? 0 :
                marksList.stream().mapToDouble(m -> m.getMarksObtained() * 100.0 / m.getMaxMarks()).average().orElse(0);

        return PerformanceReport.builder()
                .studentId(student.getId())
                .rollNo(student.getRollNo())
                .name(student.getName())
                .branch(student.getBranch())
                .semester(student.getSemester())
                .attendancePerSubject(attendance)
                .overallAttendance(overall)
                .attendanceShortage(overall < AttendanceService.SHORTAGE_THRESHOLD)
                .marksList(subjectMarksList)
                .overallPercentage(overallPct)
                .build();
    }
}
