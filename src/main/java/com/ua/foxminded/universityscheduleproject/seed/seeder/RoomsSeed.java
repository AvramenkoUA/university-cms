package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.RoomRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class RoomsSeed {

    private final RoomRepository repository;
    private final Logger log = LoggerFactory.getLogger(RoomsSeed.class);

    public RoomsSeed(RoomRepository repository) {
        this.repository = repository;
    }

    public void seed(List<RoomEntity> rooms) {
        if (repository.count() > 0) return;
        log.debug("start seed rooms");
        repository.saveAll(rooms);
    }
}
