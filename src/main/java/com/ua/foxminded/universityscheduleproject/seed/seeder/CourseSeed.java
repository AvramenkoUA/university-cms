package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class CourseSeed {

    private static final Logger log = LoggerFactory.getLogger(CourseSeed.class);

    private final CourseRepository repository;

    public CourseSeed(CourseRepository repository) {
        this.repository = repository;
    }

    public void seed(List<CourseEntity> courses) {
        log.debug("start seed courses");
        if (repository.count() > 0) return;
        repository.saveAll(courses);
        log.debug("courses seeded successfully");
    }
}
