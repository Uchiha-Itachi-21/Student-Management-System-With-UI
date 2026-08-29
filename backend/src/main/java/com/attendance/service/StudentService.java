package com.attendance.service;

import com.attendance.exception.*;
import com.attendance.model.Student;
import com.attendance.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository repo;

    // In-memory temporary records using Collections
    private final Map<String, Student> tempStudentCache = new LinkedHashMap<>();

    public List<Student> getAll() { return repo.findAll(); }

    public Student getById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    public Student getByRollNo(String rollNo) {
        return repo.findByRollNo(rollNo)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with roll no: " + rollNo));
    }

    public List<Student> searchByName(String name) {
        return repo.findByNameContainingIgnoreCase(name);
    }

    public Student create(Student student) {
        if (repo.existsByRollNo(student.getRollNo()))
            throw new DuplicateResourceException("Roll No already exists: " + student.getRollNo());
        Student saved = repo.save(student);
        tempStudentCache.put(saved.getRollNo(), saved);
        return saved;
    }

    public Student update(Long id, Student updated) {
        Student existing = getById(id);
        if (!existing.getRollNo().equals(updated.getRollNo()) && repo.existsByRollNo(updated.getRollNo()))
            throw new DuplicateResourceException("Roll No already exists: " + updated.getRollNo());
        updated.setId(id);
        Student saved = repo.save(updated);
        tempStudentCache.put(saved.getRollNo(), saved);
        return saved;
    }

    public void delete(Long id) {
        Student s = getById(id);
        tempStudentCache.remove(s.getRollNo());
        repo.deleteById(id);
    }

    public Collection<Student> getTempCache() { return tempStudentCache.values(); }
}
