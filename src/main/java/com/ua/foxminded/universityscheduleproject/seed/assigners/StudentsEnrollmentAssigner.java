package com.ua.foxminded.universityscheduleproject.seed.assigners;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class StudentsEnrollmentAssigner {

    private static final Random random = new Random();

    private static final LocalDate[] POSSIBLE_STUDY_STARTS = {
        LocalDate.of(2019, 9, 1),
        LocalDate.of(2020, 9, 1),
        LocalDate.of(2021, 9, 1),
        LocalDate.of(2022, 9, 1)};

    private static final LocalDate[] POSSIBLE_STUDY_ENDS = {
        LocalDate.of(2023, 9, 1),
        LocalDate.of(2024, 9, 1),
        LocalDate.of(2025, 9, 1),
        LocalDate.of(2026, 9, 1)};

    private static final int POSSIBLE_GRADE_RANGE = 100;
    private static final String[] POSSIBLE_STUDY_STATUSES = {"active", "expelled"};

    private static final Logger log = LoggerFactory.getLogger(StudentsEnrollmentAssigner.class);

    public List<StudentCoursesEnrollmentEntity> assign(List<StudentEntity> students) {

        List<StudentCoursesEnrollmentEntity> allEnrollments = new ArrayList<>();

        for (StudentEntity oneStudent : students) {
            Set<CourseEntity> courses = oneStudent.getGroup().getCourses();
            for (CourseEntity oneCourse : courses) {
                int randomStartAndEndOfStudy = random.nextInt(POSSIBLE_STUDY_STARTS.length);
                log.debug("generate study start and end index for student");
                LocalDate startDate = POSSIBLE_STUDY_STARTS[randomStartAndEndOfStudy];
                log.debug("get study start for student");
                String status = POSSIBLE_STUDY_STATUSES[random.nextInt(POSSIBLE_STUDY_STATUSES.length)];
                log.debug("get status for student");
                LocalDate endDate = POSSIBLE_STUDY_ENDS[randomStartAndEndOfStudy];
                log.debug("get study end for student");
                if(status.equals("expelled")) {
                    log.debug("get study end null for student");
                    endDate =null;
                }
                int grade = random.nextInt(POSSIBLE_GRADE_RANGE);
                log.debug("get grade for student");
                StudentCoursesEnrollmentEntity newEnrollment = new StudentCoursesEnrollmentEntity(oneStudent, oneCourse,
                    startDate, status, endDate, grade);
                log.debug("generate new enrollment");
                allEnrollments.add(newEnrollment);
            }
        }
        return allEnrollments;
    }
}
