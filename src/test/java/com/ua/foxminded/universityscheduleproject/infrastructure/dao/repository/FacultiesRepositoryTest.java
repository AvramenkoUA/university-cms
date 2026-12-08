package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;


import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;


import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
    classes = {FacultyRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class FacultiesRepositoryTest {

    @Autowired
    FacultyRepository repository;

    @Test
    void shouldReturnTrue_whenFacultyExists() {
        boolean result = repository.existsByName("test name one");
        assertTrue(result);
    }

    @Test
    void shouldReturnFalse_whenFacultyDoesNotExist() {
        boolean result = repository.existsByName("testt name one");
        assertFalse(result);
    }

    @Test
    void shouldReturnFacultyWithCourse_whenValidDataProvided() {
        FacultyEntity result = repository.findWithCourses(1L).orElseThrow();
        assertEquals(1L, result.getId());
        assertEquals(1, result.getCourses().size());
        assertEquals(1L, result.getCourses().stream().findFirst().orElseThrow().getId());
    }

    @Test
    void findWithCourses_shouldReturnEmptyOptional_whenValidDataProvided() {
        Optional<FacultyEntity> result = repository.findWithCourses(5L);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnFacultyWithGroups_whenValidDataProvided() {
        FacultyEntity result = repository.findWithGroup(1L).orElseThrow();
        assertEquals(1L, result.getId());
        assertEquals(1, result.getGroups().size());
        assertEquals(1L, result.getCourses().stream().findFirst().orElseThrow().getId());
    }

    @Test
    void findWIthGroups_shouldReturnEmptyOptional_whenValidDataProvided() {
        Optional<FacultyEntity> result = repository.findWithGroup(5L);
        assertTrue(result.isEmpty());
    }
}
