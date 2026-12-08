package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class UsersGenerator {

    private static final Logger log = LoggerFactory.getLogger(UsersGenerator.class);
    private final Random random = new Random();

    private static final String[] firstNames = {
        "Liam", "Noah", "Oliver", "Elijah", "James",
        "William", "Benjamin", "Lucas", "Henry", "Alexander",
        "Mason", "Michael", "Ethan", "Daniel", "Jacob",
        "Logan", "Jackson", "Levi", "Sebastian", "Mateo",
        "Jack", "Owen", "Theodore", "Aiden", "Samuel",
        "Joseph", "John", "David", "Wyatt", "Matthew",
        "Luke", "Asher", "Carter", "Julian", "Grayson",
        "Leo", "Jayden", "Gabriel", "Isaac", "Lincoln",
        "Anthony", "Hudson", "Dylan", "Ezra", "Thomas",
        "Charles", "Christopher", "Jaxon", "Maverick", "Josiah"
    };

    private static final String[] lastNames = {
        "Smith", "Johnson", "Williams", "Brown", "Jones",
        "Garcia", "Miller", "Davis", "Rodriguez", "Martinez",
        "Hernandez", "Lopez", "Gonzalez", "Wilson", "Anderson",
        "Thomas", "Taylor", "Moore", "Jackson", "Martin",
        "Lee", "Perez", "Thompson", "White", "Harris",
        "Sanchez", "Clark", "Ramirez", "Lewis", "Robinson",
        "Walker", "Young", "Allen", "King", "Wright",
        "Scott", "Torres", "Nguyen", "Hill", "Flores",
        "Green", "Adams", "Nelson", "Baker", "Hall",
        "Rivera", "Campbell", "Mitchell", "Carter", "Roberts"
    };

    public List<UserEntity> generate() {
        List<UserEntity> users = new ArrayList<>();
        for (int i = 0; i < 1092; i++) {
            String firstName = firstNames[random.nextInt(firstNames.length)];
            String lastName = lastNames[random.nextInt(lastNames.length)];
            String login = firstName.toLowerCase() + random.nextInt(999999);
            String password = lastName.toLowerCase() + random.nextInt(9999) + firstName;
            users.add(new UserEntity(firstName, lastName, login, password));
        }
        log.debug("generated {} users", users.size());
        return users;
    }
}
