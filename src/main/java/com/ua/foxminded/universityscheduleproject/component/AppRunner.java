package com.ua.foxminded.universityscheduleproject.component;

import com.ua.foxminded.universityscheduleproject.seed.SeedArchitecture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@ConditionalOnProperty(
    name = "app.seeding.enable",
    havingValue = "true",
    matchIfMissing = true
)
@Profile("dev")
@Component
public class AppRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AppRunner.class);
    private final SeedArchitecture seedArchitecture;

    public AppRunner(SeedArchitecture seedArchitecture) {
        this.seedArchitecture = seedArchitecture;
    }

    public void run(String... args) {

        log.info("Application start");
        log.info("start seeding database");
        seedArchitecture.seed();
        log.info("database seeding completed");
    }
}
