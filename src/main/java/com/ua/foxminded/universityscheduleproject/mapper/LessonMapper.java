package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.LessonDto;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import org.springframework.stereotype.Component;

@Component
public class LessonMapper {

    public LessonDto map(LessonEntity entity) {
        return LessonDto.builder().id(entity.getId()).time(entity.getTime()).build();
    }

    public LessonDto mapWithAllFields(LessonEntity entity, CourseDto course, TeacherDto teacher, RoomDto room) {
        return LessonDto.builder().id(entity.getId()).time(entity.getTime()).course(course)
            .teacher(teacher).room(room).build();
    }
}

