package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

@Component
public class RoomsGenerator {

    private static final Logger log = LoggerFactory.getLogger(RoomsGenerator.class);
    private static final Random random = new Random();

    public List<RoomEntity> generate(List<BuildingEntity> buildings) {
        log.debug("start rooms generating");
        return IntStream.range(0, 100).mapToObj(i -> new RoomEntity(100L + i, random.nextLong(25, 31),
                buildings.get(i / 10))).toList();
    }
}
