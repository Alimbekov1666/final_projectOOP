package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.model.Enrollment;
import com.alatoo.lms.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EnrollmentService {
    public static final String PENDING = "PENDING";
    public static final String ACCEPTED = "ACCEPTED";
    public static final String REJECTED = "REJECTED";

    private final EnrollmentRepository enrollments;
    private final UserService userService;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository enrollments, UserService userService, CourseService courseService) {
        this.enrollments = enrollments;
        this.userService = userService;
        this.courseService = courseService;
    }

    /** Student asks to join a course. */
    @Transactional
    public Enrollment request(Long studentId, Long courseId) {
        var existing = enrollments.findByStudentIdAndCourseId(studentId, courseId);
        if (existing.isPresent()) {
            Enrollment e = existing.get();
            if (REJECTED.equals(e.getStatus())) {            // allow asking again after a rejection
                e.setStatus(PENDING);
                e.setRequestedAt(LocalDateTime.now());
                return e;
            }
            throw new BusinessException("You have already requested or joined this course.");
        }
        return create(studentId, courseId, PENDING);
    }

    /** Admin adds one student directly. */
    @Transactional
    public Enrollment addStudent(Long courseId, Long studentId) {
        var existing = enrollments.findByStudentIdAndCourseId(studentId, courseId);
        if (existing.isPresent()) {
            existing.get().setStatus(ACCEPTED);
            return existing.get();
        }
        return create(studentId, courseId, ACCEPTED);
    }

    /** Admin enrolls a whole group; returns how many students were newly accepted. */
    @Transactional
    public int addGroup(Long courseId, Long groupId) {
        int changed = 0;
        for (AppUser s : userService.studentsOfGroup(groupId)) {
            var existing = enrollments.findByStudentIdAndCourseId(s.getId(), courseId);
            if (existing.isEmpty()) {
                create(s.getId(), courseId, ACCEPTED);
                changed++;
            } else if (!ACCEPTED.equals(existing.get().getStatus())) {
                existing.get().setStatus(ACCEPTED);
                changed++;
            }
        }
        return changed;
    }

    @Transactional
    public Enrollment accept(Long enrollmentId) { return setStatus(enrollmentId, ACCEPTED); }

    @Transactional
    public Enrollment reject(Long enrollmentId) { return setStatus(enrollmentId, REJECTED); }

    @Transactional
    public Enrollment remove(Long enrollmentId) {
        Enrollment e = get(enrollmentId);
        enrollments.delete(e);
        return e;
    }

    public List<Enrollment> forCourse(Long courseId) { return enrollments.findByCourseIdOrderByStudentFullNameAsc(courseId); }

    public List<Enrollment> acceptedForCourse(Long courseId) {
        return enrollments.findByCourseIdAndStatusOrderByStudentFullNameAsc(courseId, ACCEPTED);
    }

    public List<Enrollment> pending() { return enrollments.findByStatusOrderByRequestedAtAsc(PENDING); }

    public long pendingCount() { return enrollments.countByStatus(PENDING); }

    public long acceptedCount(Long courseId) { return enrollments.countByCourseIdAndStatus(courseId, ACCEPTED); }

    public List<Course> acceptedCourses(Long studentId) {
        return enrollments.findByStudentIdAndStatus(studentId, ACCEPTED).stream()
                .map(Enrollment::getCourse)
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .toList();
    }

    public List<Course> pendingCourses(Long studentId) {
        return enrollments.findByStudentIdAndStatus(studentId, PENDING).stream().map(Enrollment::getCourse).toList();
    }

    /** courseId -> status, used by the catalog page. */
    public Map<Long, String> statusByCourse(Long studentId) {
        Map<Long, String> map = new HashMap<>();
        enrollments.findByStudentId(studentId).forEach(e -> map.put(e.getCourse().getId(), e.getStatus()));
        return map;
    }

    public boolean isAccepted(Long studentId, Long courseId) {
        return enrollments.findByStudentIdAndCourseId(studentId, courseId)
                .map(e -> ACCEPTED.equals(e.getStatus())).orElse(false);
    }

    private Enrollment create(Long studentId, Long courseId, String status) {
        Enrollment e = new Enrollment();
        e.setStudent(userService.get(studentId));
        e.setCourse(courseService.get(courseId));
        e.setStatus(status);
        e.setRequestedAt(LocalDateTime.now());
        return enrollments.save(e);
    }

    private Enrollment setStatus(Long id, String status) {
        Enrollment e = get(id);
        e.setStatus(status);
        return e;
    }

    private Enrollment get(Long id) {
        return enrollments.findById(id).orElseThrow(() -> new BusinessException("Enrollment not found."));
    }
}
