package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.BuildingRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class BuildingSeed {

    private final BuildingRepository repository;
    private final Logger log = LoggerFactory.getLogger(BuildingSeed.class);

    public BuildingSeed(BuildingRepository repository) {
        this.repository = repository;
    }

    public void seed(List<BuildingEntity> buildings) {
        if (repository.count() > 0) return;
        log.debug("start seed buildings");
        repository.saveAll(buildings);
    }
}
