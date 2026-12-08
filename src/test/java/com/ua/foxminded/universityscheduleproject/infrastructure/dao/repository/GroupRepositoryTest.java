package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Import(TestcontainersConfiguration.class)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
classes = {GroupRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class GroupRepositoryTest {

    @Autowired
    GroupRepository repository;

    @Test
    void shouldReturnTrue_whenBuildingExists() {
        boolean result = repository.existsByName("test name one");
        assertTrue(result);
    }

    @Test
    void shouldReturnFalse_whenBuildingDoesNotExist() {
        boolean result = repository.existsByName("mainn building");
        assertFalse(result);
    }
}
