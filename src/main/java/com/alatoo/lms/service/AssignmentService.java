package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.AppUser;
import com.alatoo.lms.model.Assignment;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.model.Enrollment;
import com.alatoo.lms.model.Submission;
import com.alatoo.lms.repository.AssignmentRepository;
import com.alatoo.lms.repository.SubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AssignmentService {

    /** An assignment together with one student's submission (may be null). */
    public record AssignmentView(Assignment assignment, Submission submission) {
        public Assignment getAssignment() { return assignment; }
        public Submission getSubmission() { return submission; }
    }

    /** A student row on the grading page. */
    public record GradeRow(AppUser student, Submission submission) {
        public AppUser getStudent() { return student; }
        public Submission getSubmission() { return submission; }
    }

    private final AssignmentRepository assignments;
    private final SubmissionRepository submissions;
    private final EnrollmentService enrollmentService;
    private final CourseService courseService;
    private final UserService userService;

    public AssignmentService(AssignmentRepository assignments, SubmissionRepository submissions,
                             EnrollmentService enrollmentService, CourseService courseService, UserService userService) {
        this.assignments = assignments;
        this.submissions = submissions;
        this.enrollmentService = enrollmentService;
        this.courseService = courseService;
        this.userService = userService;
    }

    @Transactional
    public Assignment publish(Long courseId, String kind, String title, String description, LocalDateTime due, Integer maxGrade) {
        if (title == null || title.isBlank()) throw new BusinessException("Title is required.");
        if (!java.util.Set.of("HOMEWORK", "MIDTERM", "FINAL").contains(kind)) throw new BusinessException("Unknown type: " + kind);
        if (due == null) throw new BusinessException("Please choose a due date.");
        int max = maxGrade == null ? 100 : maxGrade;
        if (max < 1 || max > 100) throw new BusinessException("Maximum grade must be between 1 and 100.");
        Assignment a = new Assignment();
        a.setCourse(courseService.get(courseId));
        a.setKind(kind);
        a.setTitle(title.trim());
        a.setDescription(description);
        a.setDueDate(due);
        a.setMaxGrade(max);
        return assignments.save(a);
    }

    public Assignment get(Long id) {
        return assignments.findById(id).orElseThrow(() -> new BusinessException("Assignment not found."));
    }

    @Transactional
    public void delete(Long id) { assignments.delete(get(id)); }

    public List<Assignment> forCourse(Long courseId) { return assignments.findByCourseIdOrderByDueDateAsc(courseId); }

    /** Student submits (or re-submits, until graded) an answer. Returns the assignment. */
    @Transactional
    public Assignment submit(Long assignmentId, Long studentId, String content) {
        Assignment a = get(assignmentId);
        if (!"HOMEWORK".equals(a.getKind())) throw new BusinessException("Exams are not submitted online.");
        if (!enrollmentService.isAccepted(studentId, a.getCourse().getId())) {
            throw new BusinessException("You are not enrolled in this course.");
        }
        if (content == null || content.isBlank()) throw new BusinessException("Write your answer or paste a link first.");
        Submission s = submissions.findByAssignmentIdAndStudentId(assignmentId, studentId).orElseGet(() -> {
            Submission n = new Submission();
            n.setAssignment(a);
            n.setStudent(userService.get(studentId));
            return n;
        });
        if (s.getGrade() != null) throw new BusinessException("This work is already graded and cannot be changed.");
        s.setContent(content.trim());
        s.setSubmittedAt(LocalDateTime.now());
        submissions.save(s);
        return a;
    }

    /** Admin grades a student's work (creates an empty submission if the student sent nothing). */
    @Transactional
    public Assignment grade(Long assignmentId, Long studentId, Integer grade, String feedback) {
        Assignment a = get(assignmentId);
        if (grade == null || grade < 0 || grade > a.getMaxGrade()) {
            throw new BusinessException("Grade must be between 0 and " + a.getMaxGrade() + ".");
        }
        Submission s = submissions.findByAssignmentIdAndStudentId(assignmentId, studentId).orElseGet(() -> {
            Submission n = new Submission();
            n.setAssignment(a);
            n.setStudent(userService.get(studentId));
            return n;
        });
        s.setGrade(grade);
        s.setFeedback(feedback);
        submissions.save(s);
        return a;
    }

    @Transactional
    public Assignment clearGrade(Long assignmentId, Long studentId) {
        Assignment a = get(assignmentId);
        submissions.findByAssignmentIdAndStudentId(assignmentId, studentId).ifPresent(s -> s.setGrade(null));
        return a;
    }

    /** All accepted students of the course with their submissions, for grading. */
    public List<GradeRow> gradeRows(Long assignmentId) {
        Assignment a = get(assignmentId);
        List<Submission> subs = submissions.findByAssignmentId(assignmentId);
        return enrollmentService.acceptedForCourse(a.getCourse().getId()).stream()
                .map(Enrollment::getStudent)
                .map(st -> new GradeRow(st, subs.stream().filter(x -> x.getStudent().equals(st)).findFirst().orElse(null)))
                .toList();
    }

    /** Assignments of one course with the student's submission. */
    public List<AssignmentView> viewsFor(Long courseId, Long studentId) {
        return forCourse(courseId).stream()
                .map(a -> new AssignmentView(a, submissions.findByAssignmentIdAndStudentId(a.getId(), studentId).orElse(null)))
                .toList();
    }

    /** Not-yet-submitted work in all of the student's courses, earliest deadline first. */
    public List<AssignmentView> timeline(Long studentId) {
        List<Long> ids = enrollmentService.acceptedCourses(studentId).stream().map(Course::getId).toList();
        if (ids.isEmpty()) return List.of();
        return assignments.findByCourseIdInOrderByDueDateAsc(ids).stream()
                .map(a -> new AssignmentView(a, submissions.findByAssignmentIdAndStudentId(a.getId(), studentId).orElse(null)))
                .filter(v -> v.submission() == null)
                .toList();
    }
}
