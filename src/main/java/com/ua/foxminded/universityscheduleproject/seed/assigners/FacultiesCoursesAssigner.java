package com.ua.foxminded.universityscheduleproject.seed.assigners;


import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class FacultiesCoursesAssigner {

    private static final Logger log = LoggerFactory.getLogger(FacultiesCoursesAssigner.class);
    private static final Random random = new Random();
    private static final int COURSES_COUNT_ON_FACULTY = 5;

    public void assign(List<FacultyEntity> faculties, List<CourseEntity> courses) {
        log.debug("start assigning courses to faculties");
        for (FacultyEntity faculty : faculties) {
            for (int i = 0; i < COURSES_COUNT_ON_FACULTY; i++) {
                Set<CourseEntity> oneFacultyCourses = faculty.getCourses();
                while (oneFacultyCourses.size() < COURSES_COUNT_ON_FACULTY) {
                    oneFacultyCourses.add(courses.get(random.nextInt(courses.size())));
                }
            }
            log.debug("courses assigned to faculties");
        }
    }
}
