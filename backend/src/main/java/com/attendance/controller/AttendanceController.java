package com.attendance.controller;

import com.attendance.model.Attendance;
import com.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttendanceController {

    private final AttendanceService service;

    @PostMapping
    public ResponseEntity<Attendance> mark(
            @RequestParam Long studentId,
            @RequestParam String subject,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam boolean present) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.mark(studentId, subject, date, present));
    }

    @PutMapping("/{id}")
    public Attendance update(@PathVariable Long id, @RequestParam boolean present) {
        return service.update(id, present);
    }

    @GetMapping("/student/{studentId}")
    public List<Attendance> getByStudent(@PathVariable Long studentId) {
        return service.getByStudent(studentId);
    }

    @GetMapping("/date")
    public List<Attendance> getByDate(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.getByDate(date);
    }

    @GetMapping("/percentage/{studentId}")
    public Map<String, Double> getPercentage(@PathVariable Long studentId) {
        return service.getAttendancePercentage(studentId);
    }

    @GetMapping("/shortage/{studentId}")
    public Map<String, Boolean> checkShortage(@PathVariable Long studentId) {
        return Map.of("shortage", service.hasAttendanceShortage(studentId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
