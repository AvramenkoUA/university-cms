package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.LessonRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class LessonsSeed {
    private final LessonRepository repository;
    private final Logger log = LoggerFactory.getLogger(LessonsSeed.class);

    public LessonsSeed(LessonRepository repository) {
        this.repository = repository;
    }

    public void seed(List<LessonEntity> rooms) {
        if (repository.count() > 0) return;
        log.debug("start seed rooms");
        repository.saveAll(rooms);
    }
}
