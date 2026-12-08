package com.ua.foxminded.universityscheduleproject.seed.assigners;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TeacherCourseAssigner {

    private static final Logger log = LoggerFactory.getLogger(TeacherCourseAssigner.class);
    private static final int TEACHERS_PER_COURSE = 3;

    public List<TeacherEntity> assignTeachers(List<UserEntity> users, List<CourseEntity> courses) {
        List<TeacherEntity> teachersEntities = new ArrayList<>();
        int teachersCount = 2;
        for (CourseEntity oneCourse : courses) {
            for (int i = 0; i < TEACHERS_PER_COURSE; i++) {
                UserEntity oneUser = users.get(teachersCount);
                oneUser.setRole(Role.TEACHER);
                    TeacherEntity newTeacher = new TeacherEntity(oneCourse, oneUser);
                    teachersEntities.add(newTeacher);
                    oneCourse.getTeacher().add(newTeacher);
                    teachersCount++;
            }
        }
        log.debug("Distributed {} teachers to {} courses", users.size(), courses.size());
        return teachersEntities;
    }
}
