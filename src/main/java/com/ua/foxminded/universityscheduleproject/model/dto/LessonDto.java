package com.ua.foxminded.universityscheduleproject.model.dto;

import java.time.LocalDateTime;

public class LessonDto {

    private final Long id;
    private final LocalDateTime time;
    private final CourseDto course;
    private final TeacherDto teacher;
    private final RoomDto room;

    public LessonDto(Builder builder) {
        this.id = builder.id;
        this.time = builder.time;
        this.course = builder.course;
        this.teacher = builder.teacher;
        this.room = builder.room;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public CourseDto getCourse() {
        return course;
    }

    public TeacherDto getTeacher() {
        return teacher;
    }

    public RoomDto getRoom() {
        return room;
    }

    public static class Builder {
        private Long id;
        private LocalDateTime time;
        private CourseDto course;
        private TeacherDto teacher;
        private RoomDto room;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder time(LocalDateTime time) {
            this.time = time;
            return this;
        }

        public Builder course(CourseDto course) {
            this.course = course;
            return this;
        }

        public Builder teacher(TeacherDto teacher) {
            this.teacher = teacher;
            return this;
        }

        public Builder room(RoomDto room) {
            this.room = room;
            return this;
        }

        public LessonDto build() {
            return new LessonDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
