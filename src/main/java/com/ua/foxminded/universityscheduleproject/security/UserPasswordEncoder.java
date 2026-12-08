package com.ua.foxminded.universityscheduleproject.security;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserPasswordEncoder {

    private final PasswordEncoder passwordEncoder;
    private static final Logger log = LoggerFactory.getLogger(UserPasswordEncoder.class);

    public UserPasswordEncoder(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    public void encode(List<UserEntity> users) {
        log.info("start encoding passwords");
        for (UserEntity oneUser : users) {
            oneUser.setPassword(passwordEncoder.encode(oneUser.getPassword()));
        }
    }
}
