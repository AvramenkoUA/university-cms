package com.ua.foxminded.universityscheduleproject.model.entity;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "courses")
public class CourseEntity {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "course_id_seq")
    @SequenceGenerator(name = "course_id_seq", sequenceName = "course_id_seq",
        allocationSize = 5)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @OneToMany(mappedBy = "course")
    private List<TeacherEntity> teacher = new ArrayList<>();

    @ManyToMany(mappedBy = "courses")
    private List<FacultyEntity> faculties = new ArrayList<>();

    @ManyToMany(mappedBy = "courses")
    private List<GroupEntity> groups = new ArrayList<>();

    @OneToMany(mappedBy = "course")
    private List<LessonEntity> lessons;

    @OneToMany(mappedBy = "course")
    private Set<StudentCoursesEnrollmentEntity> enrollments;


    protected CourseEntity() {
    }

    public CourseEntity(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public CourseEntity( Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<TeacherEntity> getTeacher() {
        return teacher;
    }

    public List<FacultyEntity> getFaculties() {
        return faculties;
    }

    public List<GroupEntity> getGroups() {
        return groups;
    }

    public List<LessonEntity> getLessons() {
        return lessons;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTeacher(List<TeacherEntity> teacher) {
        this.teacher = teacher;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
