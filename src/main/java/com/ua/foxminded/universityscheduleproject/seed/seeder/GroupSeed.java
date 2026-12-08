package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.GroupRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class GroupSeed {

    private static final Logger log = LoggerFactory.getLogger(GroupSeed.class);
    private final GroupRepository repository;

    public GroupSeed(GroupRepository repository) {
        this.repository = repository;
    }

    public void seed(List<GroupEntity> groups) {
        log.debug("start seed groups");
        if (repository.count() > 0) return;
        repository.saveAllAndFlush(groups);
        log.debug("groups seeded successfully");
    }
}
