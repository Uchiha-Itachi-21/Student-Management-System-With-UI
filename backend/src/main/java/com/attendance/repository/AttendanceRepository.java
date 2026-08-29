package com.attendance.repository;

import com.attendance.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByStudentIdAndSubject(Long studentId, String subject);
    List<Attendance> findByDate(LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.subject = :subject")
    long countByStudentIdAndSubject(Long studentId, String subject);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.subject = :subject AND a.present = true")
    long countPresentByStudentIdAndSubject(Long studentId, String subject);

    boolean existsByStudentIdAndDateAndSubject(Long studentId, LocalDate date, String subject);
}
