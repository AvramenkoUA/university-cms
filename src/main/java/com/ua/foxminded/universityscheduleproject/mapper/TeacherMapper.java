package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import org.springframework.stereotype.Component;

@Component
public class TeacherMapper {

    public TeacherDto mapWithUser(TeacherEntity entity) {
        return TeacherDto.builder().id(entity.getUser().getId()).first_name(entity.getUser().getFirstName())
            .last_name(entity.getUser().getLastName())
            .login(entity.getUser().getLogin()).password(entity.getUser().getPassword()).build();
    }

    public TeacherDto mapWithCourse(TeacherEntity entity, CourseDto courseDto) {
        return TeacherDto.builder().id(entity.getUser().getId()).first_name(entity.getUser().getFirstName())
            .last_name(entity.getUser().getLastName())
            .login(entity.getUser().getLogin()).password(entity.getUser().getPassword()).course(courseDto).build();}

    public TeacherDto mapWithCoursesAndUser(TeacherEntity entity, CourseDto course, UserDto user) {
        return TeacherDto.builder().id(entity.getId()).user(user).course(course).build();
    }
}
