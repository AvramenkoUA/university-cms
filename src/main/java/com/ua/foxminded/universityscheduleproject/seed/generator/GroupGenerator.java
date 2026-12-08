package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

// TODO: separate responsibility of assigning Faculties

@Component
public class GroupGenerator {

    private static final Logger log = LoggerFactory.getLogger(GroupGenerator.class);
    private final Random random = new Random();

    private static final String[] groupNames = {"CS-101", "CS-102", "CS-201", "CS-202", "CS-301", "CS-302", "SE-101", "SE-102", "SE-201", "SE-202",
            "IT-101", "IT-102", "IT-201", "IT-202", "AI-101", "AI-201", "DS-101", "DS-201", "NET-101", "NET-201", "MATH-101",
            "MATH-102", "MATH-201", "PHY-101", "PHY-201", "CHEM-101", "CHEM-201", "BIO-101", "BIO-201", "ENG-101", "ENG-201",
            "ME-101", "ME-201", "EE-101", "EE-201", "ECON-101", "ECON-201", "BUS-101", "BUS-201", "LAW-101", "LAW-201", "MED-101",
            "MED-201", "HUM-101", "HUM-201", "STAT-101", "STAT-201", "CYB-101", "CYB-201", "DEV-301"
    };

    public List<GroupEntity> generate(List<FacultyEntity> faculties) {

        log.debug("generate groups");
        return IntStream.range(0, groupNames.length).mapToObj(i ->
                new GroupEntity(groupNames[i], faculties.get(random.nextInt(faculties.size())))).toList();
    }
}
