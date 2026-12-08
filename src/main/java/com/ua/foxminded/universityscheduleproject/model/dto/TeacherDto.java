package com.ua.foxminded.universityscheduleproject.model.dto;

public class TeacherDto {

    private final Long id;
    private final String first_name;
    private final String last_name;
    private final String password;
    private final String login;
    private final CourseDto course;
    private final UserDto user;

    public TeacherDto(Builder builder) {
        this.id = builder.id;
        this.first_name = builder.first_name;
        this.last_name = builder.last_name;
        this.login = builder.login;
        this.password = builder.password;
        this.course = builder.course;
        this.user = builder.user;
    }

    public Long getId() {
        return id;
    }

    public String getFistName() {
        return first_name;
    }

    public String getLastName() {
        return last_name;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public CourseDto getCourse() {
        return course;
    }

    public UserDto getUser() {
        return user;
    }

    public static class Builder {
        private Long id;
        private String first_name;
        private String last_name;
        private String password;
        private String login;
        private CourseDto course;
        private UserDto user;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder first_name(String first_name) {
            this.first_name = first_name;
            return this;
        }

        public Builder last_name(String last_name) {
            this.last_name = last_name;
            return this;
        }

        public Builder login(String login) {
            this.login = login;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder course(CourseDto course) {
            this.course = course;
            return this;
        }

        public Builder user(UserDto user) {
            this.user = user;
            return this;
        }

        public TeacherDto build() {
            return new TeacherDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
