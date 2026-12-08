package com.ua.foxminded.universityscheduleproject.model.dto;

import java.util.List;

public class CourseDto {

    private final Long id;
    private final String name;
    private final String description;
    private final List<FacultyDto> faculties;
    private final List<GroupDto> groups;

    private CourseDto(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.description = builder.description;
        this.faculties = builder.faculties;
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

    public List<FacultyDto> getFaculties() {
        return faculties;
    }

    public List<GroupDto> getGroups() {
        return groups;
    }

    public static class Builder {
        private Long id;
        private String name;
        private String description;
        private List<FacultyDto> faculties;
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

        public Builder faculties(List<FacultyDto> faculties) {
            this.faculties = faculties;
            return this;
        }

        public Builder groups(List<GroupDto> groups) {
            this.groups = groups;
            return this;
        }

        public CourseDto build() {
            return new CourseDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
