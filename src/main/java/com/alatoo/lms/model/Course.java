package com.alatoo.lms.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "course")
public class Course {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 100)
    private String department;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 20)
    private String color = "#0f6cbf";

    @Column(nullable = false)
    private Integer credits = 3;

    @Column(name = "weight_attendance", nullable = false)
    private Integer weightAttendance = 10;

    @Column(name = "weight_assignments", nullable = false)
    private Integer weightAssignments = 30;

    @Column(name = "weight_midterm", nullable = false)
    private Integer weightMidterm = 20;

    @Column(name = "weight_final", nullable = false)
    private Integer weightFinal = 40;

    public Course() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer credits) { this.credits = credits; }
    public Integer getWeightAttendance() { return weightAttendance; }
    public void setWeightAttendance(Integer weightAttendance) { this.weightAttendance = weightAttendance; }
    public Integer getWeightAssignments() { return weightAssignments; }
    public void setWeightAssignments(Integer weightAssignments) { this.weightAssignments = weightAssignments; }
    public Integer getWeightMidterm() { return weightMidterm; }
    public void setWeightMidterm(Integer weightMidterm) { this.weightMidterm = weightMidterm; }
    public Integer getWeightFinal() { return weightFinal; }
    public void setWeightFinal(Integer weightFinal) { this.weightFinal = weightFinal; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return getClass().hashCode(); }

    @Override
    public String toString() {
        return "Course{" + "id=" + id + ", code=" + code + ", title=" + title + ", department=" + department + ", credits=" + credits + "}";
    }
}
