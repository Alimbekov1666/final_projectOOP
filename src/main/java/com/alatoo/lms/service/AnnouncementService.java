package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.Announcement;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.repository.AnnouncementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AnnouncementService {
    private final AnnouncementRepository announcements;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public AnnouncementService(AnnouncementRepository announcements, CourseService courseService,
                               EnrollmentService enrollmentService) {
        this.announcements = announcements;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    /** courseId == null means "for everybody". */
    @Transactional
    public Announcement post(Long courseId, String title, String body) {
        if (title == null || title.isBlank()) throw new BusinessException("Announcement title is required.");
        Announcement a = new Announcement();
        a.setCourse(courseId == null ? null : courseService.get(courseId));
        a.setTitle(title.trim());
        a.setBody(body);
        return announcements.save(a);
    }

    @Transactional
    public void delete(Long id) { announcements.deleteById(id); }

    public List<Announcement> all() { return announcements.findAllByOrderByCreatedAtDesc(); }

    public List<Announcement> forCourse(Long courseId) { return announcements.findByCourseIdOrderByCreatedAtDesc(courseId); }

    /** Global announcements plus those of the student's courses. */
    public List<Announcement> forStudent(Long studentId) {
        List<Long> ids = new ArrayList<>(enrollmentService.acceptedCourses(studentId).stream().map(Course::getId).toList());
        if (ids.isEmpty()) ids.add(-1L);
        return announcements.findGlobalOrInCourses(ids);
    }
}
