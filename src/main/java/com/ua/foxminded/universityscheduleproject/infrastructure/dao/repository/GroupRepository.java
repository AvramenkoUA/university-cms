package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface GroupRepository extends JpaRepository<GroupEntity, Long> {

    boolean existsByName(String name);

    @Query("""
        select (count(g)> 0) from GroupEntity g
         where g.faculty.id = :facultyId
         and g.name = :groupName""")
    boolean existsGroupByNameOnRequestedFaculty(Long facultyId, String groupName);

    @Query("""
        select g from GroupEntity g
        left join fetch g.faculty
        """)
    List<GroupEntity> allGroupsWithFaculties();
}
