package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import org.springframework.stereotype.Component;

// TODO : is it correct when there is another one mapper inside other mapper??

@Component
public class BuildingMapper {

    public BuildingDto map(BuildingEntity entity) {
        return BuildingDto.builder().id(entity.getId()).name(entity.getName()).address(entity.getAddress()).build();
    }
}
