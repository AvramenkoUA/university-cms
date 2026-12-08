package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class LessonsGenerator {

    private static final Logger log = LoggerFactory.getLogger(LessonsGenerator.class);
    private static final Random random = new Random();
    private static final Long MAXIMUM_PARALLEL_LESSONS = 3L;
    private static final Long STUDIES_DAYS = 5L;
    private static final Long MAXIMUM_ONE_DAY_LESSONS = 4L;
    private static final LocalDate monday = LocalDate.of(2026, 8, 3);

    private static final LocalTime[] LESSON_START_TIMES = {
            LocalTime.of(8, 0),
            LocalTime.of(9, 45),
            LocalTime.of(11, 30),
            LocalTime.of(13, 15)
    };

    public List<LessonEntity> generate(List<CourseEntity> courses, List<RoomEntity> rooms) {

        List<LessonEntity> lessons = new ArrayList<>();
        for (int oneLessonWeekly = 0; oneLessonWeekly < STUDIES_DAYS; oneLessonWeekly++) {
            for (int oneLessonDayly = 0; oneLessonDayly < MAXIMUM_ONE_DAY_LESSONS; oneLessonDayly++) {
                List<LessonEntity> parallelLessons = new ArrayList<>();
                while (parallelLessons.size() < MAXIMUM_PARALLEL_LESSONS) {
                    LocalDateTime oneLessonsTime = LocalDateTime.of(monday.plusDays(oneLessonWeekly), LESSON_START_TIMES[oneLessonDayly]);
                    CourseEntity oneLessonsCourse = courses.get(random.nextInt(courses.size()));
                    TeacherEntity oneLessonsTeacher = oneLessonsCourse.getTeacher().get(random.nextInt(oneLessonsCourse.getTeacher().size()));
                    RoomEntity room = rooms.get(random.nextInt(rooms.size()));
                    if (parallelLessons.stream().anyMatch(lesson -> lesson.getTeacher().equals(oneLessonsTeacher))
                            || parallelLessons.stream().anyMatch(lesson -> lesson.getRoom().equals(room)))
                        continue;
                    parallelLessons.add(new LessonEntity(oneLessonsTime, oneLessonsCourse, oneLessonsTeacher, room));
                }
                lessons.addAll(parallelLessons);
                log.debug("lessons generated and assigned to rooms and courses successfully");
            }
        }
        return lessons;
    }
}
