package com.ua.foxminded.universityscheduleproject.seed.assigners;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class GroupCourseAssigner {

    private static final int COURSES_COUNT_ON_ONE_GROUP = 3;
    private static final Logger log = LoggerFactory.getLogger((GroupCourseAssigner.class));
    private static final Random random = new Random();

    public void assign(List<GroupEntity> groups, List<CourseEntity> courses) {

        log.debug("start assign courses to groups");
        for (GroupEntity group : groups) {
            while (group.getCourses().size() < COURSES_COUNT_ON_ONE_GROUP) {
                Set<CourseEntity> groupCourses = group.getCourses();
                if (groupCourses.size() < COURSES_COUNT_ON_ONE_GROUP) {
                    groupCourses.add(courses.get(random.nextInt(courses.size())));
                }
            }
        }
        log.debug("courses assigned to groups");
    }
}
