package com.ua.foxminded.universityscheduleproject.model.entity.composition;

import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
public class StudentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "student_id_seq")
    @SequenceGenerator(name = "student_id_seq",
        sequenceName = "student_id_seq",
        allocationSize = 1)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private GroupEntity group;

    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @OneToMany(mappedBy = "student")
    private Set<StudentCoursesEnrollmentEntity> enrollments = new HashSet<>();

    protected StudentEntity() {
    }

    public StudentEntity(Long id, GroupEntity group, UserEntity user) {
        this.id = id;
        this.group = group;
        this.user = user;
    }

    public StudentEntity(GroupEntity group, UserEntity user) {
        this.group = group;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GroupEntity getGroup() {
        return group;
    }

    public Set<StudentCoursesEnrollmentEntity> getEnrollments() {
        return enrollments;
    }

    public void setGroup(GroupEntity group) {
        this.group = group;
    }

    public UserEntity getUser() {
        return user;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }
}
