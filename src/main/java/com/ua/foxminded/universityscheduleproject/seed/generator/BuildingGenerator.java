package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class BuildingGenerator {

    private static final Logger log = LoggerFactory.getLogger(BuildingGenerator.class);

    private static final String[] buildingNames = {
            "Main Building",
            "Science Center",
            "Engineering Hall",
            "Technology Building",
            "Innovation Center",
            "Business School",
            "Mathematics Building",
            "Research Complex",
            "Computer Science Center",
            "Library Building"
    };

    private static final String[] buildingAddresses = {
            "1 University Avenue",
            "15 Science Street",
            "42 Engineering Road",
            "8 Technology Boulevard",
            "27 Innovation Drive",
            "10 Business Lane",
            "55 Mathematics Street",
            "99 Research Park",
            "18 Computer Way",
            "5 Library Square"
    };

    public List<BuildingEntity> generate() {
        log.debug("start buildings generating");
        return IntStream.range(0, buildingNames.length).mapToObj(i -> new BuildingEntity(buildingNames[i],
                buildingAddresses[i])).toList();
    }
}
