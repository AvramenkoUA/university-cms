package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.BuildingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface BuildingRepository extends JpaRepository<BuildingEntity, Long> {

    Optional<BuildingEntity> findByName(String name);

    boolean existsByName(String name);

    @Query("select distinct b from BuildingEntity b " +
            "left join fetch b.rooms r " +
            "where b.name = :name")
    Optional<BuildingEntity> findByNameWithRooms(String name);
}
