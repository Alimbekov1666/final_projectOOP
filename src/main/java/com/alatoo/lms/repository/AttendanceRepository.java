package com.alatoo.lms.repository;

import com.alatoo.lms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByCourseIdAndClassDate(Long courseId, LocalDate date);
    List<Attendance> findByCourseIdAndStudentId(Long courseId, Long studentId);
    Optional<Attendance> findByCourseIdAndStudentIdAndClassDate(Long courseId, Long studentId, LocalDate date);

    @Query("select distinct a.classDate from Attendance a where a.course.id = :cid order by a.classDate desc")
    List<LocalDate> findDates(@Param("cid") Long courseId);
}
