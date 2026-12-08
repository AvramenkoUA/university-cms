package com.ua.foxminded.universityscheduleproject.exceptions;

public class CourseNotFoundException extends ServiceException {
    public CourseNotFoundException(String message) {
        super(message);
    }
}
