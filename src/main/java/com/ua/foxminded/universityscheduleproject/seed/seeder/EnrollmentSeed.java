package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.StudentCourseEnrollmentRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class EnrollmentSeed {

    private final StudentCourseEnrollmentRepository repository;
    private final Logger log = LoggerFactory.getLogger("EnrollmentSeed");

    public EnrollmentSeed(StudentCourseEnrollmentRepository repository) {
        this.repository = repository;
    }

    public void seed(List<StudentCoursesEnrollmentEntity> enrollments) {
        log.debug("start seed enrollments");
        if (repository.count() > 0) return;
        repository.saveAll(enrollments);
        log.debug("enrollments seeded successfully");
    }
}
