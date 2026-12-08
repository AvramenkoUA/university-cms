package com.ua.foxminded.universityscheduleproject.model.dto;


import java.util.List;
import java.util.Set;

public class FacultyDto {

    private final Long id;
    private final String name;
    private final String description;
    private final Set<CourseDto> courses;
    private final List<GroupDto> groups;

    public FacultyDto(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = builder.description;
        this.courses = builder.courses;
        this.groups = builder.groups;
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

    public Set<CourseDto> getCourses() {
        return courses;
    }

    public List<GroupDto> getGroups() {
        return groups;
    }

    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private Set<CourseDto> courses;
        private List<GroupDto> groups;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder courses(Set<CourseDto> courses) {
            this.courses = courses;
            return this;
        }

        public Builder groups(List<GroupDto> groups) {
            this.groups = groups;
            return this;
        }

        public FacultyDto build() {
            return new FacultyDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
