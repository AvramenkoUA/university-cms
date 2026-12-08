package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AdminRepository extends JpaRepository<AdminEntity, Long> {

    @Query(
        """
            select a from AdminEntity a
            left join fetch a.user u
            where a.id =:id
            """)
    Optional<AdminEntity> findWIthUsersFields(Long id);

    @Query("""
        select a from AdminEntity a
        left join fetch a.user
        """)
    List<AdminEntity> allAdmins();
}
