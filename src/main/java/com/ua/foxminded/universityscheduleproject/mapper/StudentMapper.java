package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.dto.StudentDto;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {


    public StudentDto mapWithGroup(StudentEntity student, GroupDto group) {
        return StudentDto.builder().id(student.getId()).firstName(student.getUser().getFirstName()).
            lastName(student.getUser().getLastName()).login(student.getUser().getLogin())
            .password(student.getUser().getPassword()).group(group).build();
    }

    public StudentDto mapStudentWithUser(StudentEntity student) {
        return StudentDto.builder().id(student.getId()).firstName(student.getUser().getFirstName()).
            lastName(student.getUser().getLastName())
            .login(student.getUser().getLogin()).password(student.getUser().getPassword()).build();
    }

    public StudentDto mapStudentWithGroupsAndUser(StudentEntity student, GroupDto group, UserDto user) {
        return StudentDto.builder().id(student.getId()).group(group).user(user).build();
    }
}
