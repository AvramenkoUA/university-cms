package com.ua.foxminded.universityscheduleproject.model.dto;

import java.time.LocalDate;

public class EnrollmentDto {

    private final Long id;
    private final LocalDate studyStart;
    private final String studyStatus;
    private final LocalDate studyEnd;
    private final int grade;

    private EnrollmentDto(Builder builder) {
        this.id = builder.id;
        this.studyStart = builder.studyStart;
        this.studyStatus = builder.studyStatus;
        this.studyEnd = builder.studyEnd;
        this.grade = builder.grade;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getStartTime() {
        return studyStart;
    }

    public String getStudyStatus() {
        return studyStatus;
    }

    public LocalDate getEndTime() {
        return studyEnd;
    }

    public int getGrade() {
        return grade;
    }

    public static class Builder {

        private Long id;
        private LocalDate studyStart;
        private String studyStatus;
        private LocalDate studyEnd;
        private int grade;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder studyStart(LocalDate studyStart) {
            this.studyStart = studyStart;
            return this;
        }

        public Builder studyStatus(String studyStatus) {
            this.studyStatus = studyStatus;
            return this;
        }

        public Builder studyEnd(LocalDate studyEnd) {
            this.studyEnd = studyEnd;
            return this;
        }

        public Builder grade(int grade) {
            this.grade = grade;
            return this;
        }

        public EnrollmentDto build() {
            return new EnrollmentDto(this);
        }
    }

    public static Builder builder() {
        return new Builder();
    }
}
