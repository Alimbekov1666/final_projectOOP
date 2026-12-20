package com.alatoo.lms.repository;

import com.alatoo.lms.model.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByCourseIdOrderByDueDateAsc(Long courseId);
    List<Assignment> findByCourseIdInOrderByDueDateAsc(Collection<Long> courseIds);
}
