package com.ua.foxminded.universityscheduleproject.model.dto;

import java.util.List;

public class GroupDto {

    private final Long id;
    private final String name;
    private final FacultyDto faculty;
    private final List<CourseDto> courses;
    private final List<StudentDto> students;

    public GroupDto(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.faculty = builder.faculty;
        this.courses = builder.courses;
        this.students = builder.students;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public FacultyDto getFaculty() {
        return faculty;
    }

    public List<CourseDto> getCourses() {
        return courses;
    }

    public List<StudentDto> getStudents() {
        return students;
    }

    public static class Builder {
        private Long id;
        private String name;
        private FacultyDto faculty;
        private List<CourseDto> courses;
        private List<StudentDto> students;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder faculty(FacultyDto faculty) {
            this.faculty = faculty;
            return this;
        }

        public Builder courses(List<CourseDto> courses) {
            this.courses = courses;
            return this;
        }

        public Builder students(List<StudentDto> students) {
            this.students = students;
            return this;
        }

        public GroupDto build() {
            return new GroupDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
