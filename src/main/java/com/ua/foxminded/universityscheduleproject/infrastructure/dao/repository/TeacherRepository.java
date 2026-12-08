package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<TeacherEntity, Long> {

    @Query("""
        select t from TeacherEntity t
        left join fetch t.user u
        where t.id = :id
        """)
    Optional<TeacherEntity> findByIdWithUser(Long id);

    @Query("""
        select (count(t) > 0) from TeacherEntity t
        where t.id = :teacherId
        and exists (
        select l from LessonEntity l
        where l.teacher = t
        and l.time = :time)
        """)
    boolean existsTeachersLessonByTime(Long teacherId, LocalDateTime time);


    @Query("""
        select t from TeacherEntity t
        where t.course.id = :courseId
        and not exists (
        select l from LessonEntity l
        where l.teacher = t
        and l.time = :time)
        """)
    List<TeacherEntity> findAvailableTeacher(Long courseId, LocalDateTime time);

    @Query("""
        select t from TeacherEntity t
        left join fetch t.course
        left join fetch t.user
        """)
    List<TeacherEntity> allTeachersWithCoursesAndUsers();
}
