package com.ua.foxminded.universityscheduleproject.model.entity.composition;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "teachers")
public class TeacherEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "teacher_id_seq")
    @SequenceGenerator(name = "teacher_id_seq",
        sequenceName = "teacher_id_seq",
        allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private CourseEntity course;

    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @OneToMany(mappedBy = "teacher")
    private List<LessonEntity> lessons;

    protected TeacherEntity() {
    }

    public TeacherEntity(Long id, CourseEntity course, UserEntity user) {
        this.id = id;
        this.course = course;
        this.user = user;
    }

    public TeacherEntity(CourseEntity course, UserEntity user) {
        this.course = course;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CourseEntity getCourse() {
        return course;
    }

    public void setCourse(CourseEntity course) {
        this.course = course;
    }

    public List<LessonEntity> getLessons() {
        return lessons;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }
}

