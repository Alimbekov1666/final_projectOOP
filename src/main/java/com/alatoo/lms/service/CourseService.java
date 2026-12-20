package com.alatoo.lms.service;

import com.alatoo.lms.exception.BusinessException;
import com.alatoo.lms.model.Course;
import com.alatoo.lms.repository.CourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository courses;

    public CourseService(CourseRepository courses) {
        this.courses = courses;
    }

    public List<Course> all() { return courses.findAllByOrderByTitleAsc(); }

    public long count() { return courses.count(); }

    public Course get(Long id) {
        return courses.findById(id).orElseThrow(() -> new BusinessException("Course not found."));
    }

    /** Creates a course (id == null) or updates an existing one. */
    @Transactional
    public Course save(Course form) {
        if (isBlank(form.getCode()) || isBlank(form.getTitle())) {
            throw new BusinessException("Course code and title are required.");
        }
        String code = form.getCode().trim();
        courses.findByCode(code).ifPresent(existing -> {
            if (!existing.getId().equals(form.getId())) {
                throw new BusinessException("A course with code " + code + " already exists.");
            }
        });
        int credits = form.getCredits() == null ? 3 : form.getCredits();
        if (credits < 1 || credits > 10) throw new BusinessException("Credits must be between 1 and 10.");
        int[] w = {nz(form.getWeightAttendance()), nz(form.getWeightAssignments()), nz(form.getWeightMidterm()), nz(form.getWeightFinal())};
        for (int x : w) if (x < 0 || x > 100) throw new BusinessException("Each weight must be between 0 and 100.");
        if (w[0] + w[1] + w[2] + w[3] != 100) throw new BusinessException("Grade weights must add up to 100 (now " + (w[0] + w[1] + w[2] + w[3]) + ").");
        Course target = form.getId() == null ? new Course() : get(form.getId());
        target.setCode(code);
        target.setTitle(form.getTitle().trim());
        target.setDepartment(form.getDepartment());
        target.setDescription(form.getDescription());
        target.setCredits(credits);
        target.setWeightAttendance(w[0]);
        target.setWeightAssignments(w[1]);
        target.setWeightMidterm(w[2]);
        target.setWeightFinal(w[3]);
        target.setColor(isBlank(form.getColor()) ? "#0f6cbf" : form.getColor());
        return courses.save(target);
    }

    @Transactional
    public void delete(Long id) {
        courses.delete(get(id));
    }

    private static int nz(Integer v) { return v == null ? 0 : v; }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
