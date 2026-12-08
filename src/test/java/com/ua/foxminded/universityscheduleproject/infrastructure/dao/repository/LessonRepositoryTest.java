package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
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
    classes = {LessonRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class LessonRepositoryTest {

    @Autowired
    LessonRepository repository;

    @Test
    void shouldFindByTime_whenValidDataProvided() {
        LocalDateTime timeForRequest = LocalDateTime.parse("2026-08-03T08:00:00");
        List<LessonEntity> result = repository.findByTime(timeForRequest);
        assertEquals(1, result.size());
    }

    @Test
    void shouldReturnEmptyListByTime_whenValidDataProvided() {
        LocalDateTime timeForRequest = LocalDateTime.parse("2026-08-03T07:00:00");
        List<LessonEntity> result = repository.findByTime(timeForRequest);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnTrue_whenRequestedLessonExistsByRoomAndTime() {
        LocalDateTime timeForRequest = LocalDateTime.parse("2026-08-03T08:00:00");
        Long roomId = 1L;
        boolean result = repository.existsByRoomAndTime(roomId, timeForRequest);

        assertTrue(result);
    }

    @Test
    void shouldReturnFalse_whenRequestedLessonDoesNotExistByRoomAndTime() {
        LocalDateTime timeForRequest = LocalDateTime.parse("2026-08-03T09:00:00");
        Long roomId = 1L;
        boolean result = repository.existsByRoomAndTime(roomId, timeForRequest);

        assertFalse(result);
    }

    @Test
    void shouldReturnLessonWithAllFields_whenValidDataProvided() {
        LessonEntity result = repository.findByIdWithAllFields(1L).orElseThrow();

        assertEquals(1L, result.getId());
        assertEquals(1L, result.getRoom().getId());
        assertEquals(1L, result.getTeacher().getId());
        assertEquals(1L, result.getCourse().getId());
    }
}
