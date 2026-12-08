package com.ua.foxminded.universityscheduleproject.seed.assigners;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class StudentGroupAssigner {

    private static final int MAX_STUDENTS_IN_GROUP = 21;
    private static final int MIN_STUDENTS_IN_GROUP = 10;
    private static final Logger log = LoggerFactory.getLogger(StudentGroupAssigner.class);

    public List<StudentEntity> assignStudents(List<UserEntity> users, List<GroupEntity> groups,
                                              List<TeacherEntity> teachers) {

        List<StudentEntity> studentsEntities = new ArrayList<>();
        int userCount = 92;
        int maxCapacity = groups.size() * MAX_STUDENTS_IN_GROUP;
        for (GroupEntity group : groups) {
            for (int i = 0; i < MIN_STUDENTS_IN_GROUP; i++) {
                UserEntity oneUser = users.get(userCount);
                oneUser.setRole(Role.STUDENT);
                StudentEntity newStudent = new StudentEntity(group, oneUser);
                group.getStudents().add(newStudent);
                studentsEntities.add(newStudent);
                userCount++;
            }
        }
        log.debug("Distributed minimum users among groups.");
        while (userCount < users.size()) {
            if (userCount >= maxCapacity) break;
            for (GroupEntity group : groups) {
                List<StudentEntity> oneGroupStudents = group.getStudents();
                if (userCount >= users.size()) {
                    break;
                }
                if (oneGroupStudents.size() < MAX_STUDENTS_IN_GROUP) {
                    UserEntity user = users.get(userCount);
                    user.setRole(Role.STUDENT);
                    StudentEntity oneNewStudent = new StudentEntity(group, user);
                    group.getStudents().add(oneNewStudent);
                    studentsEntities.add(oneNewStudent);
                    userCount++;
                }
            }
        }
        log.debug("Distributed rest users to Groups");
        return studentsEntities;
    }
}
