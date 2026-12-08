package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CourseRepository extends JpaRepository<CourseEntity, Long> {

    boolean existsByName(String name);

    @Query("""
         select c from CourseEntity c
        left join fetch c.groups
        where c.id = :id""")
    Optional<CourseEntity> findByIdWithGroups(Long id);

    @Query("""
        select c from CourseEntity c
        left join fetch c.faculties
        where c.id = :id""")
    Optional<CourseEntity> findByIdWithFaculties(Long id);

    boolean existsByDescription(String description);

}
