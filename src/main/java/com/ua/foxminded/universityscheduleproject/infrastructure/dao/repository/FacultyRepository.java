package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<FacultyEntity, Long> {


    boolean existsByName(String name);

    @Query("select distinct f from FacultyEntity f " +
        "left join fetch f.courses c " +
        "where f.id = :id")
    Optional<FacultyEntity> findWithCourses(Long id);

    @Query("select distinct f from FacultyEntity f " +
        "left join fetch f.groups g " +
        "where f.id =:id")
    Optional<FacultyEntity> findWithGroup(Long id);

    @Query("""
        select f from FacultyEntity f
        where f.id not in(
        select f2.id from CourseEntity c
        join c.faculties f2
        where c.id = :courseId)
        """)
    List<FacultyEntity> facultiesNotOnRequestedCourse(Long courseId);


}
