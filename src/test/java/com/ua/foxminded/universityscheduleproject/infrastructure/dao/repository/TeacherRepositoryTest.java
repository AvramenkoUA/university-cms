package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Import(TestcontainersConfiguration.class)
@DataJpaTest(includeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE,
    classes = {TeacherRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class TeacherRepositoryTest {

    @Autowired
    TeacherRepository repository;

    @Test
    void shouldReturnTeacherWithUserField_whenValidDataProvided() {
        TeacherEntity result = repository.findByIdWithUser(1L).orElseThrow();

        assertEquals(1L, result.getId());
        assertEquals(1L, result.getUser().getId());
    }

    @Test
    void shouldReturnTrue_whenTeacherExistsByTime() {
        Long teacherId = 1L;
        LocalDateTime dateTime = LocalDateTime.parse("2026-08-03T08:00:00");
        boolean result = repository.existsTeachersLessonByTime(teacherId, dateTime);

        assertTrue(result);
    }

    @Test
    void shouldReturnFalse_whenTeacherDoesNotHaveLessonAtTime() {
        Long teacherId = 1L;
        LocalDateTime dateTime = LocalDateTime.parse("2026-08-03T09:00:00");
        boolean result = repository.existsTeachersLessonByTime(teacherId, dateTime);

        assertFalse(result);
    }

    @Test
    void shouldReturnAvailableTeacher_whenTeacherHasNoLessonAtTime() {
        Long courseId = 1L;
        LocalDateTime dateTime = LocalDateTime.parse("2026-08-03T09:00:00");
        List<TeacherEntity> result = repository.findAvailableTeacher(courseId, dateTime);

        assertFalse(result.isEmpty());
    }

    @Test
    void shouldReturnEmptyList_whenTeacherHasLessonAtTime() {
        Long courseId = 1L;
        LocalDateTime dateTime = LocalDateTime.parse("2026-08-03T08:00:00");
        List<TeacherEntity> result = repository.findAvailableTeacher(courseId, dateTime);

        assertTrue(result.isEmpty());
    }
}
