package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.StudentRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class StudentSeed {

    private static final Logger log = LoggerFactory.getLogger(StudentSeed.class);
    private final StudentRepository repository;

    public StudentSeed(StudentRepository repository) {
        this.repository = repository;
    }

    public void seed(List<StudentEntity> students) {
        log.debug("start seed students");
        if (repository.count() > 0) return;
        log.debug("students seeded successfully");
        repository.saveAll(students);
    }
}
