package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class FacultyGenerator {

    private static final Logger log = LoggerFactory.getLogger(FacultyGenerator.class);

    String[] facultyNames = {
            "Faculty of Computer Science", "Faculty of Mathematics",
            "Faculty of Physics", "Faculty of Engineering",
            "Faculty of Economics", "Faculty of Business Administration",
            "Faculty of Law", "Faculty of Medicine",
            "Faculty of Humanities", "Faculty of Natural Sciences"
    };

    String[] facultyDescriptions = {
            "Provides education in computer science, software engineering, and information technologies.",
            "Focuses on mathematics, statistics, and applied mathematical sciences.",
            "Offers programs in theoretical and experimental physics.",
            "Prepares specialists in various fields of engineering and technology.",
            "Studies economics, finance, and economic policy.",
            "Provides education in management, marketing, and entrepreneurship.",
            "Offers programs in legal studies, international law, and public law.",
            "Educates future doctors, researchers, and healthcare professionals.",
            "Focuses on history, philosophy, languages, and cultural studies.",
            "Studies biology, chemistry, environmental science, and related disciplines."
    };

    public List<FacultyEntity> generate() {
        log.debug("generate faculties");
        return IntStream.range(0, facultyNames.length).mapToObj(i ->
                new FacultyEntity(facultyNames[i], facultyDescriptions[i])).toList();
    }
}
