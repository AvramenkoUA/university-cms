package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.FacultyRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Component
@Transactional
public class FacultySeed {

    private static final Logger log = LoggerFactory.getLogger(FacultySeed.class);
    private final FacultyRepository repository;

    public FacultySeed(FacultyRepository repository) {
        this.repository = repository;
    }

    public void seed(List<FacultyEntity> faculties) {
        log.debug("start seed Faculties");
        if (repository.count() > 0) return;
        repository.saveAll(faculties);
        log.debug("faculties seeded successfully");
    }
}
