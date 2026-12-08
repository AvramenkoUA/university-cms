package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
classes = {StudentRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class StudentRepositoryTest {

    @Autowired
    StudentRepository repository;

    @Test
    void shouldReturnStudentWithGroupAndUserField_whenValidDataProvided() {
        StudentEntity result = repository.findByIdWithGroupAndUser(1L).orElseThrow();

        assertEquals(1L, result.getId());
        assertEquals(5L, result.getUser().getId());
        assertEquals(1L, result.getGroup().getId());
    }

    @Test
    void shouldReturnStudentWithUserField_whenValidDataProvided() {
        StudentEntity result = repository.findByIdWithUser(2L).orElseThrow();

        assertEquals(2L, result.getId());
        assertEquals(6L, result.getUser().getId());
    }
}
