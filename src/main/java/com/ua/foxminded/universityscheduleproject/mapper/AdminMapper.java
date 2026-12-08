package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.AdminDto;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import org.springframework.stereotype.Component;

@Component
public class AdminMapper {

    public AdminDto map(AdminEntity entity) {
        return new AdminDto.Builder().id(entity.getId()).firstName(entity.getUser().getFirstName())
            .lastName(entity.getUser().getLastName()).login(entity.getUser().getLogin())
            .password(entity.getUser().getPassword()).build();
    }
    public AdminDto mapWIthUser(AdminEntity entity, UserDto user) {
        return new AdminDto.Builder().id(entity.getId()).user(user).build();
    }
}
