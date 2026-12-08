package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.TeacherRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TeacherSeed {

    private static final Logger log = LoggerFactory.getLogger(TeacherSeed.class);
    private final TeacherRepository repository;

    public TeacherSeed(TeacherRepository repository) {
        this.repository = repository;
    }

    public void seed(List<TeacherEntity> teachers) {
        log.debug("start seed teachers");
        if (repository.count() > 0) return;
        repository.saveAll(teachers);
        log.debug("teachers seeded successfully");
    }
}
