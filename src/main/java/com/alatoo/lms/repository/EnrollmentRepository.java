package com.alatoo.lms.repository;

import com.alatoo.lms.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findByStudentIdAndStatus(Long studentId, String status);
    List<Enrollment> findByCourseIdOrderByStudentFullNameAsc(Long courseId);
    List<Enrollment> findByCourseIdAndStatusOrderByStudentFullNameAsc(Long courseId, String status);
    List<Enrollment> findByStatusOrderByRequestedAtAsc(String status);
    long countByStatus(String status);
    long countByCourseIdAndStatus(Long courseId, String status);
}
