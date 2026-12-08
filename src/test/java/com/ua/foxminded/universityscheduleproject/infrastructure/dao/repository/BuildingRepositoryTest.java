package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;


import com.ua.foxminded.universityscheduleproject.TestcontainersConfiguration;
import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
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
    classes = {BuildingRepository.class}))
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql(scripts = {"/sql/clear_table.sql", "/sql/sample_data.sql"})

public class BuildingRepositoryTest {

    @Autowired
    BuildingRepository repository;

    @Test
    void shouldFindBuildingByNameWithRooms_whenValidDataProvided() {

        BuildingEntity foundBuilding = repository.findByNameWithRooms("main building").orElseThrow();

        assertEquals("main building", foundBuilding.getName());
        assertEquals(1, foundBuilding.getRooms().size());
        assertEquals(1, foundBuilding.getRooms().getFirst().getId());
        assertEquals(1, foundBuilding.getRooms().getFirst().getNumber());
        assertEquals(1, foundBuilding.getRooms().getFirst().getCapacity());
    }

    @Test
    void shouldReturnEmptyOptional_whenInvalidDataProvided() {

        Optional<BuildingEntity> foundBuilding = repository.findByNameWithRooms("invalid data");

        assertTrue(foundBuilding.isEmpty());
    }

    @Test
    void shouldFindBuildingByNameWithRooms_whenBuildingHasNoRooms() {

        BuildingEntity foundBuilding = repository.findByNameWithRooms("high building").orElseThrow();

        assertEquals("high building", foundBuilding.getName());
        assertFalse(foundBuilding.getRooms().isEmpty());
        assertEquals(4, foundBuilding.getId());
    }

    @Test
    void shouldReturnTrue_whenBuildingExists() {
        boolean result = repository.existsByName("main building");
        assertTrue(result);
    }

    @Test
    void shouldReturnFalse_whenBuildingDoesNotExist() {
        boolean result = repository.existsByName("mainn building");
        assertFalse(result);
    }
}
