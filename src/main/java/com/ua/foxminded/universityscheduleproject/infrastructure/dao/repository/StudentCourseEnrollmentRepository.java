package com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository;

import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentCourseEnrollmentRepository extends JpaRepository<StudentCoursesEnrollmentEntity, Long> {
}
