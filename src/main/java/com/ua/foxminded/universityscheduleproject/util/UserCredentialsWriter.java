package com.ua.foxminded.universityscheduleproject.util;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Component
public class UserCredentialsWriter {

    private static final Logger log = LoggerFactory.getLogger(UserCredentialsWriter.class);

    public void writeUsersData(List<UserEntity> users) {
        try (
            BufferedWriter write = new BufferedWriter(
                new FileWriter("users.txt"))) {
            for (UserEntity user : users) {
                String login = user.getLogin();
                String password = user.getPassword();
                String role = user.getRole().name();
                write.write(login + " " + password + " " + role);
                write.newLine();
            }
        } catch (IOException e) {
            log.error("Failed to write user credentials", e);
        }
    }
}
