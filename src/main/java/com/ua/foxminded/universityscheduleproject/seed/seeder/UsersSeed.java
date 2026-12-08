package com.ua.foxminded.universityscheduleproject.seed.seeder;

import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.security.UserPasswordEncoder;
import com.ua.foxminded.universityscheduleproject.util.UserCredentialsWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Transactional
public class UsersSeed {

    private static final Logger log = LoggerFactory.getLogger(UsersSeed.class);
    private final UserRepository repository;
    private final UserCredentialsWriter userCredentialsWriter;
    private final UserPasswordEncoder userPasswordEncoder;



    public UsersSeed(UserRepository repository, UserCredentialsWriter userCredentialsWriter,
                     UserPasswordEncoder userPasswordEncoder) {
        this.repository = repository;
        this.userCredentialsWriter = userCredentialsWriter;
        this.userPasswordEncoder = userPasswordEncoder;
    }

    public void seed(List<UserEntity> users) {
        log.debug("start seed users");
        if (repository.count() > 0) return;
        log.info("users seeded successfully");
        // Save Users data for tests
        userCredentialsWriter.writeUsersData(users);
        userPasswordEncoder.encode(users);
        repository.saveAll(users);
    }
}
