package com.ua.foxminded.universityscheduleproject.model.entity;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "groups")
public class GroupEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "group_id_seq")
    @SequenceGenerator(name = "group_id_seq", sequenceName = "group_id_seq",
        allocationSize = 5)
    private Long id;

    @Column(name = "name")
    private String name;

    @ManyToOne
    @JoinColumn(name = "faculty_id")
    private FacultyEntity faculty;

    @ManyToMany
    @JoinTable(name = "courses_groups",
    joinColumns = @JoinColumn(name = "group_id"),
    inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<CourseEntity> courses = new HashSet<>();

    @OneToMany(mappedBy = "group")
    private List<StudentEntity> students = new ArrayList<>();

    private GroupEntity() {
    }

    public GroupEntity(Long id, String name, FacultyEntity faculty) {
        this.id = id;
        this.name = name;
        this.faculty = faculty;
    }

    public GroupEntity(String name, FacultyEntity faculty) {
        this.name = name;
        this.faculty = faculty;
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FacultyEntity getFaculty() {
        return faculty;
    }

    public Set<CourseEntity> getCourses() {return courses; }

    public List<StudentEntity> getStudents() {
        return students;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFaculty(FacultyEntity faculty) {
        this.faculty = faculty;
    }
}
