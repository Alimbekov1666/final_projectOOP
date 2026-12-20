package com.alatoo.lms.controller;

import com.alatoo.lms.model.*;
import com.alatoo.lms.service.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final UserService users;
    private final CourseService courses;
    private final EnrollmentService enrollments;
    private final AssignmentService assignments;
    private final AnnouncementService announcements;
    private final AttendanceService attendance;
    private final GradeService grades;

    public AdminController(UserService users, CourseService courses, EnrollmentService enrollments,
                           AssignmentService assignments, AnnouncementService announcements,
                           AttendanceService attendance, GradeService grades) {
        this.users = users;
        this.courses = courses;
        this.enrollments = enrollments;
        this.assignments = assignments;
        this.announcements = announcements;
        this.attendance = attendance;
        this.grades = grades;
    }

    //  dashboard
    @GetMapping
    public String dashboard(Model m) {
        m.addAttribute("studentCount", users.studentCount());
        m.addAttribute("groupCount", users.groups().size());
        m.addAttribute("courseCount", courses.count());
        m.addAttribute("pending", enrollments.pending());
        return "admin/dashboard";
    }

    //  groups
    @GetMapping("/groups")
    public String groups(Model m) {
        m.addAttribute("groups", users.groups());
        return "admin/groups";
    }

    @GetMapping("/groups/{id}")
    public String group(@PathVariable Long id, Model m) {
        m.addAttribute("group", users.group(id));
        m.addAttribute("students", users.studentsOfGroup(id));
        m.addAttribute("courses", courses.all());
        return "admin/group";
    }

    //  courses
    @GetMapping("/courses")
    public String courseList(Model m) {
        m.addAttribute("courses", courses.all());
        return "admin/courses";
    }

    @GetMapping("/courses/new")
    public String newCourse(Model m) {
        m.addAttribute("course", new Course());
        return "admin/course-form";
    }

    @GetMapping("/courses/{id}/edit")
    public String editCourse(@PathVariable Long id, Model m) {
        m.addAttribute("course", courses.get(id));
        return "admin/course-form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@ModelAttribute("course") Course form, RedirectAttributes ra) {
        Course saved = courses.save(form);
        ra.addFlashAttribute("success", "Course saved: " + saved.getTitle());
        return "redirect:/admin/courses/" + saved.getId();
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes ra) {
        courses.delete(id);
        ra.addFlashAttribute("success", "Course deleted.");
        return "redirect:/admin/courses";
    }

    @GetMapping("/courses/{id}")
    public String course(@PathVariable Long id, Model m) {
        m.addAttribute("course", courses.get(id));
        m.addAttribute("enrollments", enrollments.forCourse(id));
        m.addAttribute("assignments", assignments.forCourse(id));
        m.addAttribute("announcements", announcements.forCourse(id));
        m.addAttribute("students", users.students());
        m.addAttribute("groups", users.groups());
        return "admin/course";
    }

    //  enrollment (accept students)
    @PostMapping("/enrollments/{id}/accept")
    public String accept(@PathVariable Long id, @RequestParam(required = false) String back, RedirectAttributes ra) {
        Enrollment e = enrollments.accept(id);
        ra.addFlashAttribute("success", e.getStudent().getFullName() + " accepted to " + e.getCourse().getCode());
        return redirectTo(back, "/admin/courses/" + e.getCourse().getId());
    }

    @PostMapping("/enrollments/{id}/reject")
    public String reject(@PathVariable Long id, @RequestParam(required = false) String back, RedirectAttributes ra) {
        Enrollment e = enrollments.reject(id);
        ra.addFlashAttribute("success", e.getStudent().getFullName() + " rejected.");
        return redirectTo(back, "/admin/courses/" + e.getCourse().getId());
    }

    @PostMapping("/enrollments/{id}/remove")
    public String remove(@PathVariable Long id, RedirectAttributes ra) {
        Enrollment e = enrollments.remove(id);
        ra.addFlashAttribute("success", e.getStudent().getFullName() + " removed from the course.");
        return "redirect:/admin/courses/" + e.getCourse().getId();
    }

    @PostMapping("/courses/{id}/add-student")
    public String addStudent(@PathVariable Long id, @RequestParam Long studentId, RedirectAttributes ra) {
        Enrollment e = enrollments.addStudent(id, studentId);
        ra.addFlashAttribute("success", e.getStudent().getFullName() + " added.");
        return "redirect:/admin/courses/" + id;
    }

    @PostMapping("/courses/{id}/add-group")
    public String addGroup(@PathVariable Long id, @RequestParam Long groupId,
                           @RequestParam(required = false) String back, RedirectAttributes ra) {
        int n = enrollments.addGroup(id, groupId);
        ra.addFlashAttribute("success", n + " student(s) enrolled from group " + users.group(groupId).getName() + ".");
        return redirectTo(back, "/admin/courses/" + id);
    }

    @PostMapping("/groups/{gid}/enroll")
    public String enrollGroup(@PathVariable Long gid, @RequestParam Long courseId, RedirectAttributes ra) {
        int n = enrollments.addGroup(courseId, gid);
        ra.addFlashAttribute("success", n + " student(s) enrolled in " + courses.get(courseId).getCode() + ".");
        return "redirect:/admin/groups/" + gid;
    }

    //  assignments & grades
    @PostMapping("/courses/{id}/assignments")
    public String publish(@PathVariable Long id, @RequestParam(defaultValue = "HOMEWORK") String kind, @RequestParam String title,
                          @RequestParam(required = false) String description,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dueDate,
                          @RequestParam(required = false) Integer maxGrade, RedirectAttributes ra) {
        Assignment a = assignments.publish(id, kind, title, description, dueDate, maxGrade);
        ra.addFlashAttribute("success", "Published: " + a.getTitle());
        return "redirect:/admin/courses/" + id;
    }

    @GetMapping("/assignments/{id}")
    public String grading(@PathVariable Long id, Model m) {
        Assignment a = assignments.get(id);
        m.addAttribute("assignment", a);
        m.addAttribute("rows", assignments.gradeRows(id));
        return "admin/assignment";
    }

    @PostMapping("/assignments/{id}/grade")
    public String grade(@PathVariable Long id, @RequestParam Long studentId, @RequestParam(required = false) Integer grade,
                        @RequestParam(required = false) String feedback, RedirectAttributes ra) {
        assignments.grade(id, studentId, grade, feedback);
        ra.addFlashAttribute("success", "Grade saved.");
        return "redirect:/admin/assignments/" + id;
    }

    @PostMapping("/assignments/{id}/clear-grade")
    public String clearGrade(@PathVariable Long id, @RequestParam Long studentId, RedirectAttributes ra) {
        assignments.clearGrade(id, studentId);
        ra.addFlashAttribute("success", "Grade removed.");
        return "redirect:/admin/assignments/" + id;
    }

    @PostMapping("/assignments/{id}/delete")
    public String deleteAssignment(@PathVariable Long id, RedirectAttributes ra) {
        Long courseId = assignments.get(id).getCourse().getId();
        assignments.delete(id);
        ra.addFlashAttribute("success", "Assignment deleted.");
        return "redirect:/admin/courses/" + courseId;
    }

    //  attendance & gradebook
    @GetMapping("/courses/{id}/attendance")
    public String attendancePage(@PathVariable Long id,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 Model m) {
        LocalDate day = date == null ? LocalDate.now() : date;
        m.addAttribute("course", courses.get(id));
        m.addAttribute("date", day);
        m.addAttribute("rows", attendance.rows(id, day));
        m.addAttribute("dates", attendance.dates(id));
        return "admin/attendance";
    }

    @PostMapping("/courses/{id}/attendance")
    public String saveAttendance(@PathVariable Long id,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam Map<String, String> params, RedirectAttributes ra) {
        Map<Long, String> statuses = new HashMap<>();
        params.forEach((k, v) -> { if (k.startsWith("status_")) statuses.put(Long.valueOf(k.substring(7)), v); });
        attendance.save(id, date, statuses);
        ra.addFlashAttribute("success", "Attendance saved for " + date + ".");
        return "redirect:/admin/courses/" + id + "/attendance?date=" + date;
    }

    @GetMapping("/courses/{id}/gradebook")
    public String gradebook(@PathVariable Long id, Model m) {
        m.addAttribute("course", courses.get(id));
        m.addAttribute("rows", grades.gradebook(id));
        return "admin/gradebook";
    }

    //  announcements
    @GetMapping("/announcements")
    public String announcementList(Model m) {
        m.addAttribute("announcements", announcements.all());
        m.addAttribute("courses", courses.all());
        return "admin/announcements";
    }

    @PostMapping("/announcements")
    public String post(@RequestParam(required = false) Long courseId, @RequestParam String title,
                       @RequestParam(required = false) String body, @RequestParam(required = false) String back,
                       RedirectAttributes ra) {
        announcements.post(courseId, title, body);
        ra.addFlashAttribute("success", "Announcement posted.");
        return redirectTo(back, "/admin/announcements");
    }

    @PostMapping("/announcements/{id}/delete")
    public String deleteAnnouncement(@PathVariable Long id, @RequestParam(required = false) String back, RedirectAttributes ra) {
        announcements.delete(id);
        ra.addFlashAttribute("success", "Announcement deleted.");
        return redirectTo(back, "/admin/announcements");
    }

    /** Only same-site relative paths are accepted as the return address. */
    private static String redirectTo(String back, String fallback) {
        boolean ok = back != null && back.startsWith("/") && !back.startsWith("//");
        return "redirect:" + (ok ? back : fallback);
    }
}
