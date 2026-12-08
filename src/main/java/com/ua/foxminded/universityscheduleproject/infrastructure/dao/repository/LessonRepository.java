package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<LessonEntity, Long> {

    List<LessonEntity> findByTime(LocalDateTime time);

    @Query("""
        select (count(l) > 0) from LessonEntity l
        where l.room.id = :roomId
        and l.time = :time
        """)
    boolean existsByRoomAndTime(Long roomId, LocalDateTime time);

    @Query("""
        select l from LessonEntity l
        left join fetch l.course
        left join fetch l.teacher
        left join fetch l.room
         where l.id = :id
        """)
    Optional<LessonEntity> findByIdWithAllFields(Long id);

    @Query("""
        select l from LessonEntity l
        left join fetch l.course
        left join fetch l.teacher
        left join fetch l.room
        """)
    List<LessonEntity> allLessons();
}
