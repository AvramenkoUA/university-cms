package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.springframework.stereotype.Component;

@Component
public class FacultyMapper {

    public FacultyDto map(FacultyEntity entity) {
        return FacultyDto.builder().id(entity.getId()).name(entity.getName()).description(entity.getDescription()).build();
    }

}
