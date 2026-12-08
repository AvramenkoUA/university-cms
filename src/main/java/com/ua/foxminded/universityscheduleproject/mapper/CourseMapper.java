package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CourseMapper {

    public CourseDto map(CourseEntity entity) {
        return CourseDto.builder().id(entity.getId()).name(entity.getName()).description(entity.getDescription()).build();
    }

    public CourseDto mapWithFacultiesAnGroups(CourseEntity entity, List<FacultyDto> faculties,
                                              List<GroupDto> groups) {
        return CourseDto.builder().id(entity.getId()).name(entity.getName()).description(entity.getDescription())
            .faculties(faculties).groups(groups).build();

    }
}
