package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.AdminRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class AdminSeed {

    private final AdminRepository repository;
    private static final Logger log = LoggerFactory.getLogger(AdminSeed.class);

    public AdminSeed(AdminRepository repository) {
        this.repository = repository;
    }

    public void seed(List<AdminEntity> admins) {
        log.debug("start seed admins");
        if(repository.count() > 0) return;
        repository.saveAll(admins);
        log.debug("admins seeded successfully");
    }
}
