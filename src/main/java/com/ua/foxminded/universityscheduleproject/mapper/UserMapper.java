package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto map(UserEntity user) {
        return UserDto.builder().id(user.getId()).firstName(user.getFirstName()).
            lastName(user.getLastName()).login(user.getLogin()).role(user.getRole()).build();
    }
}

