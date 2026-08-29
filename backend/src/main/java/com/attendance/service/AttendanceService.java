package com.attendance.service;

import com.attendance.exception.*;
import com.attendance.model.Attendance;
import com.attendance.model.Student;
import com.attendance.repository.AttendanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository repo;
    private final StudentService studentService;

    public static final double SHORTAGE_THRESHOLD = 75.0;

    public Attendance mark(Long studentId, String subject, LocalDate date, boolean present) {
        if (repo.existsByStudentIdAndDateAndSubject(studentId, date, subject))
            throw new DuplicateResourceException("Attendance already marked for " + subject + " on " + date);
        Student student = studentService.getById(studentId);
        return repo.save(Attendance.builder()
                .student(student).subject(subject).date(date).present(present).build());
    }

    public Attendance update(Long id, boolean present) {
        Attendance a = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found: " + id));
        a.setPresent(present);
        return repo.save(a);
    }

    public List<Attendance> getByStudent(Long studentId) {
        return repo.findByStudentId(studentId);
    }

    public List<Attendance> getByDate(LocalDate date) {
        return repo.findByDate(date);
    }

    public Map<String, Double> getAttendancePercentage(Long studentId) {
        List<Attendance> records = repo.findByStudentId(studentId);
        Map<String, long[]> subjectMap = new LinkedHashMap<>();
        for (Attendance a : records) {
            subjectMap.computeIfAbsent(a.getSubject(), k -> new long[]{0, 0});
            subjectMap.get(a.getSubject())[0]++;
            if (a.isPresent()) subjectMap.get(a.getSubject())[1]++;
        }
        Map<String, Double> result = new LinkedHashMap<>();
        subjectMap.forEach((sub, counts) ->
                result.put(sub, counts[0] == 0 ? 0.0 : (counts[1] * 100.0 / counts[0])));
        return result;
    }

    public boolean hasAttendanceShortage(Long studentId) {
        Map<String, Double> pct = getAttendancePercentage(studentId);
        return pct.values().stream().anyMatch(v -> v < SHORTAGE_THRESHOLD);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Attendance record not found: " + id);
        repo.deleteById(id);
    }
}
