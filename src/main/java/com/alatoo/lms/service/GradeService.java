package com.alatoo.lms.service;

import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.model.Assignment;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.model.Enrollment;
import com.alatoo.lms.model.Submission;
import com.alatoo.lms.repository.AssignmentRepository;
import com.alatoo.lms.repository.SubmissionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Final grade = weighted average of four components (weights are set per course and add up to 100):
 * attendance %, homework %, midterm %, final exam %. A component with no data yet is skipped and the
 * rest are re-scaled, so the result shows "the grade so far" until every component is available.
 * GPA = credit-weighted average of grade points over the courses that already have a grade.
 */
@Service
public class GradeService {

    public record CourseResult(Course course, Double attendance, Double assignments, Double midterm,
                               Double finalExam, Double total, String letter, Double points, boolean complete) {
        public Course getCourse() { return course; }
        public Double getAttendance() { return attendance; }
        public Double getAssignments() { return assignments; }
        public Double getMidterm() { return midterm; }
        public Double getFinalExam() { return finalExam; }
        public Double getTotal() { return total; }
        public String getLetter() { return letter; }
        public Double getPoints() { return points; }
        public boolean isComplete() { return complete; }
    }

    public record GradebookRow(AppUser student, CourseResult result, Double gpa) {
        public AppUser getStudent() { return student; }
        public CourseResult getResult() { return result; }
        public Double getGpa() { return gpa; }
    }

    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final AttendanceService attendanceService;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;

    public GradeService(AssignmentRepository assignments, SubmissionRepository submissions,
                        AttendanceService attendanceService, EnrollmentService enrollmentService,
                        CourseService courseService) {
        this.assignments = assignments;
        this.submissions = submissions;
        this.attendanceService = attendanceService;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
    }

    public CourseResult result(Course c, Long studentId) {
        Map<Long, Submission> subs = submissions.findByStudentId(studentId).stream()
                .collect(Collectors.toMap(s -> s.getAssignment().getId(), Function.identity()));
        List<Assignment> all = assignments.findByCourseIdOrderByDueDateAsc(c.getId());

        Double att = attendanceService.stat(c.getId(), studentId).percent();
        Double hw = average(all, "HOMEWORK", subs);
        Double mid = average(all, "MIDTERM", subs);
        Double fin = average(all, "FINAL", subs);

        double[] weights = {c.getWeightAttendance(), c.getWeightAssignments(), c.getWeightMidterm(), c.getWeightFinal()};
        Double[] values = {att, hw, mid, fin};
        double sum = 0, used = 0;
        boolean complete = true;
        for (int i = 0; i < 4; i++) {
            if (values[i] != null) { sum += weights[i] * values[i]; used += weights[i]; }
            else if (weights[i] > 0) complete = false;
        }
        Double total = used == 0 ? null : sum / used;
        return new CourseResult(c, att, hw, mid, fin, total,
                total == null ? null : letter(total), total == null ? null : points(total), complete);
    }

    public List<CourseResult> results(Long studentId) {
        return enrollmentService.acceptedCourses(studentId).stream().map(c -> result(c, studentId)).toList();
    }

    public Double gpa(List<CourseResult> results) {
        double pts = 0, credits = 0;
        for (CourseResult r : results) {
            if (r.points() == null) continue;
            pts += r.points() * r.course().getCredits();
            credits += r.course().getCredits();
        }
        return credits == 0 ? null : pts / credits;
    }

    public Double gpa(Long studentId) { return gpa(results(studentId)); }

    public List<GradebookRow> gradebook(Long courseId) {
        Course c = courseService.get(courseId);
        return enrollmentService.acceptedForCourse(courseId).stream()
                .map(Enrollment::getStudent)
                .map(s -> new GradebookRow(s, result(c, s.getId()), gpa(s.getId())))
                .toList();
    }

    /** Average percentage of the graded works of one kind, or null if nothing is graded yet. */
    private static Double average(List<Assignment> all, String kind, Map<Long, Submission> subs) {
        double sum = 0;
        int n = 0;
        for (Assignment a : all) {
            Submission sub = subs.get(a.getId());
            if (kind.equals(a.getKind()) && sub != null && sub.getGrade() != null) {
                sum += sub.getGrade() * 100.0 / a.getMaxGrade();
                n++;
            }
        }
        return n == 0 ? null : sum / n;
    }

    public static String letter(double p) {
        if (p >= 90) return "A";
        if (p >= 85) return "A-";
        if (p >= 80) return "B+";
        if (p >= 75) return "B";
        if (p >= 70) return "B-";
        if (p >= 65) return "C+";
        if (p >= 60) return "C";
        if (p >= 50) return "D";
        return "F";
    }

    public static double points(double p) {
        if (p >= 90) return 4.0;
        if (p >= 85) return 3.67;
        if (p >= 80) return 3.33;
        if (p >= 75) return 3.0;
        if (p >= 70) return 2.67;
        if (p >= 65) return 2.33;
        if (p >= 60) return 2.0;
        if (p >= 50) return 1.0;
        return 0.0;
    }
}
