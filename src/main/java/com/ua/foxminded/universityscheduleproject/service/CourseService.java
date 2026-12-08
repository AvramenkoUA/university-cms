package com.ua.foxminded.universityscheduleproject.service;


import com.ua.foxminded.universityscheduleproject.exceptions.CourseDescriptionAlreadyExistsException;
import com.ua.foxminded.universityscheduleproject.exceptions.CourseNameAlreadyExistsException;
import com.ua.foxminded.universityscheduleproject.exceptions.CourseNotFoundException;
import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;
    private final FacultyMapper facultyMapper;
    private final GroupMapper groupMapper;
    private static final Logger log = LoggerFactory.getLogger(CourseService.class);

    public CourseService(CourseRepository courseRepository, CourseMapper courseMapper, FacultyMapper facultyMapper,
                         GroupMapper groupMapper) {
        this.courseRepository = courseRepository;
        this.courseMapper = courseMapper;
        this.facultyMapper = facultyMapper;
        this.groupMapper = groupMapper;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CourseDto create(String name, String description) {
        ServiceValidator.requireValidString(name, "Name should not be blank");
        ServiceValidator.requireValidString(description, "Description should not be blank");
        if (courseRepository.existsByName(name)) {
            throw new CourseNameAlreadyExistsException("Course with the same name already exists");
        }
        if (courseRepository.existsByDescription(description)) {
            throw new CourseDescriptionAlreadyExistsException("Course with the description already exists");
        }
        try {
            CourseEntity entity = courseRepository.saveAndFlush(new CourseEntity(name, description));
            log.info("new Course is created");
            return courseMapper.map(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("database error due to a course creation", e);
        }
    }


    @Transactional(readOnly = true)
    public List<CourseDto> allCourses() {
        try {
            return courseRepository.findAll().stream().map(courseMapper::map).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Courses not loaded due to database exception", e);
        }
    }

    private CourseEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Course id must not be blank or null");
        CourseEntity entity = courseRepository.findById(id).orElseThrow(() ->
            new CourseNotFoundException("Course not found"));
        log.info("requested course found successfully");
        return entity;
    }

    @Transactional(readOnly = true)
    public CourseDto findById(Long id) {
        CourseEntity entity = findByIdInner(id);
        return courseMapper.map(entity);
    }

    @Transactional(readOnly = true)
    public CourseDto findByIdWithFacultiesAndGroups(Long id) {
        ServiceValidator.requirePositiveId(id, "Course id must not be blank or null");
        CourseEntity entityWithFaculties = courseRepository.findByIdWithFaculties(id).orElseThrow(
            () -> new CourseNotFoundException("Course not found"));
        List<FacultyDto> faculties = entityWithFaculties.getFaculties().stream().map(facultyMapper::map).toList();
        CourseEntity entityWithGroups = courseRepository.findByIdWithGroups(id).orElseThrow(
            () -> new CourseNotFoundException("Course not found"));
        List<GroupDto> groups = entityWithGroups.getGroups().stream().map(groupMapper::map).toList();
        return courseMapper.mapWithFacultiesAnGroups(entityWithFaculties, faculties, groups);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CourseDto updateName(Long id, String name) {
        ServiceValidator.requirePositiveId(id, "Course id must not be blank or null");
        ServiceValidator.requireValidString(name, "Course name must not be blank");
        CourseEntity courseEntity = findByIdInner(id);
        if (courseRepository.existsByName(name)) {
            throw new CourseNameAlreadyExistsException("Course with name  (" + name + ") already exists");
        }
        courseEntity.setName(name);
        try {
            courseRepository.flush();
            log.debug("Course name updated successfully");
            return courseMapper.map(courseEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Course name not updated due to a database exception", e);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CourseDto updateDescription(Long id, String description) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        ServiceValidator.requireValidString(description, "Description must not be a blank");
        if (courseRepository.existsByDescription(description)) {
            throw new CourseDescriptionAlreadyExistsException("Course with name  (" + description + ") already exists");
        }
        CourseEntity requestedEntity = findByIdInner(id);
        requestedEntity.setDescription(description);
        try {
            courseRepository.flush();
            log.info("Description updated successfully");
            return courseMapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating course Description", e);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void delete(Long id) {
        ServiceValidator.requirePositiveId(id, "Course id must not be blank or null");
        CourseEntity entity = findByIdInner(id);
        try {
            courseRepository.delete(entity);
            courseRepository.flush();
            log.debug("Course deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Course not deleted due to a database exception", e);
        }
    }
}
