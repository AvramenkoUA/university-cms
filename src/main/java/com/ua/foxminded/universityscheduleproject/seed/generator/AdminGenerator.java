package com.ua.foxminded.universityscheduleproject.seed.generator;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class AdminGenerator {

    Random random = new Random();
    private static final Logger log = LoggerFactory.getLogger(AdminGenerator.class);

    public List<AdminEntity> generate(List<UserEntity> users) {
        log.debug("start generate admins");
        List<AdminEntity> admins = new ArrayList<>();

        for (int i = 0; i < 2; i++) {
        UserEntity user = users.get(i);
            user.setRole(Role.ADMIN);
            admins.add(new AdminEntity(user));
        }
        log.debug("{} admins generated successfully", admins.size());
        return admins;
    }
}
