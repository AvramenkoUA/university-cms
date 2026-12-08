package com.ua.foxminded.universityscheduleproject.model.entity.enrollment;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "student_course_enrollment")
public class StudentCoursesEnrollmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE,
        generator = "student_course_enrollment_id_seq")
    @SequenceGenerator(name = "student_course_enrollment_id_seq",
        sequenceName = "student_course_enrollment_id_seq",
        allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentEntity student;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private CourseEntity course;

    @Column(name = "study_start")
    private LocalDate startTime;

    @Column(name = "study_status")
    private String studyStatus;

    @Column(name = "study_end")
    private LocalDate endTime;

    @Column(name = "grade")
    private int grade;

    protected StudentCoursesEnrollmentEntity() {
    }

    public StudentCoursesEnrollmentEntity(Long id, StudentEntity student, CourseEntity course,
                                          LocalDate startTime, String studyStatus, LocalDate endTime,
                                          int grade) {
        this.id = id;
        this.student = student;
        this.course = course;
        this.startTime = startTime;
        this.studyStatus = studyStatus;
        this.endTime = endTime;
        this.grade = grade;
    }

    public StudentCoursesEnrollmentEntity(StudentEntity student, CourseEntity course,
                                          LocalDate startTime, String studyStatus, LocalDate endTime,
                                          int grade) {
        this.student = student;
        this.course = course;
        this.startTime = startTime;
        this.studyStatus = studyStatus;
        this.endTime = endTime;
        this.grade = grade;
    }

    public Long getId() {
        return id;
    }

    public StudentEntity getStudent() {
        return student;
    }

    public CourseEntity getCourse() {
        return course;
    }

    public LocalDate getStartTime() {
        return startTime;
    }

    public String getStudyStatus() {
        return studyStatus;
    }

    public LocalDate getEndTime() {
        return endTime;
    }

    public int getGrade() {
        return grade;
    }

    public void setStudent(StudentEntity student) {
        this.student = student;
    }

    public void setCourse(CourseEntity course) {
        this.course = course;
    }

    public void setStartTime(LocalDate startTime) {
        this.startTime = startTime;
    }

    public void setStudyStatus(String studyStatus) {
        this.studyStatus = studyStatus;
    }

    public void setEndTime(LocalDate endTime) {
        this.endTime = endTime;
    }

    public void setGrade(int grade) {
        this.grade = grade;
    }
}
