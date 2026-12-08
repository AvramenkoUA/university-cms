package com.ua.foxminded.universityscheduleproject.model.entity;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "lessons")
public class LessonEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "lesson_id_seq")
    @SequenceGenerator(name = "lesson_id_seq",
            sequenceName = "lesson_id_seq",
            allocationSize = 1)
    private Long id;

    @Column(name = "date_time")
    private LocalDateTime time;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private CourseEntity course;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private TeacherEntity teacher;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private RoomEntity room;

    protected LessonEntity() {
    }

    public LessonEntity(LocalDateTime dateTime, CourseEntity course, TeacherEntity teacher, RoomEntity room) {
        this.time = dateTime;
        this.course = course;
        this.teacher = teacher;
        this.room = room;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public CourseEntity getCourse() {
        return course;
    }

    public TeacherEntity getTeacher() {
        return teacher;
    }

    public RoomEntity getRoom() {
        return room;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public void setCourse(CourseEntity course) {
        this.course = course;
    }

    public void setTeacher(TeacherEntity teacher) {
        this.teacher = teacher;
    }

    public void setRoom(RoomEntity room) {
        this.room = room;
    }
}
