package com.attendance.controller;

import com.attendance.dto.PerformanceReport;
import com.attendance.model.Marks;
import com.attendance.service.MarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MarksController {

    private final MarksService service;

    @PostMapping("/student/{studentId}")
    public ResponseEntity<Marks> save(@PathVariable Long studentId, @RequestBody Marks marks) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.save(studentId, marks));
    }

    @PutMapping("/{id}")
    public Marks update(@PathVariable Long id, @RequestBody Marks marks) {
        return service.update(id, marks);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/student/{studentId}")
    public List<Marks> getByStudent(@PathVariable Long studentId) {
        return service.getByStudent(studentId);
    }

    @GetMapping("/report/{studentId}")
    public PerformanceReport getReport(@PathVariable Long studentId) {
        return service.generateReport(studentId);
    }
}
