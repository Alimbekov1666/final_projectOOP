package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.model.Attendance;
import com.alatoo.lms.model.Enrollment;
import com.alatoo.lms.repository.AttendanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Attendance rule: PRESENT = 1 point, LATE = 0.5, ABSENT = 0, EXCUSED is not counted at all.
 */
@Service
public class AttendanceService {
    public static final Set<String> STATUSES = Set.of("PRESENT", "LATE", "ABSENT", "EXCUSED");

    public record Row(AppUser student, String status) {
        public AppUser getStudent() { return student; }
        public String getStatus() { return status; }
    }

    public record Stat(int present, int late, int absent, int excused, Double percent) {
        public int getPresent() { return present; }
        public int getLate() { return late; }
        public int getAbsent() { return absent; }
        public int getExcused() { return excused; }
        public Double getPercent() { return percent; }
    }

    private final AttendanceRepository attendance;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;

    public AttendanceService(AttendanceRepository attendance, EnrollmentService enrollmentService, CourseService courseService) {
        this.attendance = attendance;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
    }

    public List<LocalDate> dates(Long courseId) { return attendance.findDates(courseId); }

    /** Accepted students with their status on the given day (status is null if not marked yet). */
    public List<Row> rows(Long courseId, LocalDate date) {
        Map<Long, String> marked = attendance.findByCourseIdAndClassDate(courseId, date).stream()
                .collect(Collectors.toMap(a -> a.getStudent().getId(), Attendance::getStatus));
        return enrollmentService.acceptedForCourse(courseId).stream()
                .map(Enrollment::getStudent)
                .map(s -> new Row(s, marked.get(s.getId())))
                .toList();
    }

    /** Saves the whole class list for one day (studentId -> status). */
    @Transactional
    public void save(Long courseId, LocalDate date, Map<Long, String> statuses) {
        if (date == null) throw new BusinessException("Choose a class date.");
        if (date.isAfter(LocalDate.now())) throw new BusinessException("You cannot mark attendance for a future date.");
        var course = courseService.get(courseId);
        statuses.forEach((studentId, status) -> {
            if (!STATUSES.contains(status)) throw new BusinessException("Unknown attendance status: " + status);
            if (!enrollmentService.isAccepted(studentId, courseId)) return;
            Attendance a = attendance.findByCourseIdAndStudentIdAndClassDate(courseId, studentId, date).orElseGet(() -> {
                Attendance n = new Attendance();
                n.setCourse(course);
                n.setStudent(enrollmentService.acceptedForCourse(courseId).stream()
                        .map(Enrollment::getStudent).filter(s -> s.getId().equals(studentId)).findFirst().orElseThrow());
                n.setClassDate(date);
                return n;
            });
            a.setStatus(status);
            attendance.save(a);
        });
    }

    public Stat stat(Long courseId, Long studentId) {
        int p = 0, l = 0, a = 0, e = 0;
        for (Attendance x : attendance.findByCourseIdAndStudentId(courseId, studentId)) {
            switch (x.getStatus()) {
                case "PRESENT" -> p++;
                case "LATE" -> l++;
                case "ABSENT" -> a++;
                default -> e++;
            }
        }
        int counted = p + l + a;
        Double percent = counted == 0 ? null : (p + 0.5 * l) * 100.0 / counted;
        return new Stat(p, l, a, e, percent);
    }
}
