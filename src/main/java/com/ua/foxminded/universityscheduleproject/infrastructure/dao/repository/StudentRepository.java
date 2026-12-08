package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<StudentEntity, Long> {

    @Query("""
        select s from StudentEntity s
        left join fetch s.group
        left join fetch s.user
        where s.id = :id
        """)
    Optional<StudentEntity> findByIdWithGroupAndUser(Long id);

    @Query("""
        select s from StudentEntity s
        left join fetch s.group
        left join fetch s.user
        """)
    List<StudentEntity> allStudentsWithGroupsAndUsers();

    @Query("""
        select s from StudentEntity s
        left join fetch s.user
        where s.id = :id
        """)
    Optional<StudentEntity> findByIdWithUser(Long id);

    @Query(
        """
            select s from StudentEntity s
            left join fetch s.enrollments e
            where s.id = :id
            """)
    Optional<StudentEntity> findWithEnrollments(Long id);
}
