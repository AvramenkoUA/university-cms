package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.springframework.stereotype.Component;


@Component
public class GroupMapper {

    public GroupDto map(GroupEntity entity) {
        return GroupDto.builder().id(entity.getId()).name(entity.getName()).build();
    }

    public GroupDto mapWithFaculty(GroupEntity entity, FacultyDto faculty) {
        return GroupDto.builder().id(entity.getId()).name(entity.getName()).faculty(faculty).build();
    }

}
