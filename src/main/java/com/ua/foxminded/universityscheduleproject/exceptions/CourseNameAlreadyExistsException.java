package com.ua.foxminded.universityscheduleproject.exceptions;

public class CourseNameAlreadyExistsException extends ServiceException {
    public CourseNameAlreadyExistsException(String message) {
        super(message);
    }
}
