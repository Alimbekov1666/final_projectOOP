package com.alatoo.lms.controller;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.Assignment;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StudentController {
    private final CourseService courses;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final AnnouncementService announcements;
    private final AttendanceService attendance;
    private final GradeService gradeService;

    public StudentController(CourseService courses, EnrollmentService enrollments,
                             AssignmentService assignments, AnnouncementService announcements,
                             AttendanceService attendance, GradeService gradeService) {
        this.courses = courses;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.announcements = announcements;
        this.attendance = attendance;
        this.gradeService = gradeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@SessionAttribute("uid") Long uid, Model m) {
        m.addAttribute("courses", enrollments.acceptedCourses(uid));
        m.addAttribute("timeline", assignments.timeline(uid));
        m.addAttribute("gpa", gradeService.gpa(uid));
        m.addAttribute("announcements", announcements.forStudent(uid).stream().limit(5).toList());
        return "dashboard";
    }

    @GetMapping("/my-courses")
    public String myCourses(@SessionAttribute("uid") Long uid, Model m) {
        m.addAttribute("courses", enrollments.acceptedCourses(uid));
        m.addAttribute("pending", enrollments.pendingCourses(uid));
        return "my-courses";
    }

    @GetMapping("/catalog")
    public String catalog(@SessionAttribute("uid") Long uid, Model m) {
        m.addAttribute("courses", courses.all());
        m.addAttribute("status", enrollments.statusByCourse(uid));
        return "catalog";
    }

    @PostMapping("/courses/{id}/enroll")
    public String enroll(@PathVariable Long id, @SessionAttribute("uid") Long uid, RedirectAttributes ra) {
        enrollments.request(uid, id);
        ra.addFlashAttribute("success", "Request sent. A teacher will review it.");
        return "redirect:/catalog";
    }

    @GetMapping("/courses/{id}")
    public String course(@PathVariable Long id, @SessionAttribute("uid") Long uid, Model m) {
        if (!enrollments.isAccepted(uid, id)) throw new BusinessException("You are not enrolled in this course.");
        m.addAttribute("course", courses.get(id));
        m.addAttribute("views", assignments.viewsFor(id, uid));
        m.addAttribute("announcements", announcements.forCourse(id));
        m.addAttribute("att", attendance.stat(id, uid));
        m.addAttribute("result", gradeService.result(courses.get(id), uid));
        return "course";
    }

    @PostMapping("/assignments/{id}/submit")
    public String submit(@PathVariable Long id, @RequestParam String content,
                         @SessionAttribute("uid") Long uid, RedirectAttributes ra) {
        Assignment a = assignments.submit(id, uid, content);
        ra.addFlashAttribute("success", "Submitted: " + a.getTitle());
        return "redirect:/courses/" + a.getCourse().getId();
    }

    @GetMapping("/grades")
    public String grades(@SessionAttribute("uid") Long uid, Model m) {
        Map<Course, List<AssignmentService.AssignmentView>> byCourse = new LinkedHashMap<>();
        for (Course c : enrollments.acceptedCourses(uid)) byCourse.put(c, assignments.viewsFor(c.getId(), uid));
        m.addAttribute("byCourse", byCourse);
        List<GradeService.CourseResult> results = gradeService.results(uid);
        m.addAttribute("results", results);
        m.addAttribute("gpa", gradeService.gpa(results));
        return "grades";
    }
}
