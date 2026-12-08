package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.FacultyRepository;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class FacultyService {

    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final FacultyMapper mapper;
    private static final Logger log = LoggerFactory.getLogger(FacultyService.class);

    public FacultyService(FacultyRepository facultyRepository, CourseRepository courseRepository,
                          FacultyMapper mapper) {
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    @Transactional
    public FacultyDto create(String name, String description) {
        ServiceValidator.requireValidString(name, "Name should not be blank");
        ServiceValidator.requireValidString(description, "Description should not be blank");
        if (facultyRepository.existsByName(name)) {
            throw new ServiceException("Faculty with the same name already exists");
        }
        try {
            FacultyEntity entity = facultyRepository.saveAndFlush(new FacultyEntity(name, description));
            log.info("new Faculty is created");
            return mapper.map(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("database error due to a faculty creation", e);
        }
    }

    @Transactional
    public List<FacultyDto> allFaculties() {
        try {
            return facultyRepository.findAll().stream().map(mapper::map).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Group not loaded due to database error", e);
        }
    }

    private FacultyEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        FacultyEntity entity = facultyRepository.findById(id).orElseThrow(()
            -> new ServiceException("Faculty with id : " + id + " not found"));
        log.info("Faculty with id {} found successfully", id);
        return entity;
    }

    @Transactional(readOnly = true)
    public FacultyDto findById(Long id) {
        FacultyEntity requestedFaculty = findByIdInner(id);
        FacultyDto dto = mapper.map(requestedFaculty);
        log.info("Faculty entity parsed to dto successfully");
        return dto;
    }

    @Transactional
    public FacultyDto findWithCoursesById(Long id) {
        FacultyEntity entityWithCourses = facultyRepository.findWithCourses(id).orElseThrow(() -> new ServiceException("Faculty with id : " + id + " not found"));
        FacultyDto dtoWithCourses = mapper.map(entityWithCourses);
        log.info("Faculty entity parsed to dto successfully");
        return dtoWithCourses;
    }

    @Transactional
    public FacultyDto findWithGroupsById(Long id) {
        FacultyEntity entityWithGroups = facultyRepository.findWithGroup(id).orElseThrow(()
            -> new ServiceException("Faculty with id : " + id + " not found"));
        return mapper.map(entityWithGroups);
    }

    @Transactional
    public FacultyDto updateName(Long id, String name) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        ServiceValidator.requireValidString(name, "Name must not be a blank");
        FacultyEntity requestedEntity = findByIdInner(id);
        if (facultyRepository.existsByName(name)) {
            throw new ServiceException("Faculty with the same name already exists");
        }
        requestedEntity.setName(name);
        try {
            facultyRepository.flush();
            log.info("Name updated successfully");
            return mapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error while updating faculty name", e);
        }
    }

    @Transactional
    public FacultyDto updateDescription(Long id, String description) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        ServiceValidator.requireValidString(description, "Description must not be a blank");
        FacultyEntity requestedEntity = findByIdInner(id);
        requestedEntity.setDescription(description);
        try {
            facultyRepository.flush();
            log.info("Description updated successfully");
            return mapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error while updating faculty Description", e);
        }
    }

    @Transactional
    public FacultyDto addCourse(Long facultyId, Long courseId) {
        ServiceValidator.requirePositiveId(facultyId, "Id must be a positive");
        ServiceValidator.requirePositiveId(courseId, "Id must be a positive");
        FacultyEntity requestedEntity = findByIdInner(facultyId);
        CourseEntity requestedCourse = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        Set<CourseEntity> courses = requestedEntity.getCourses();
        if (!courses.add(requestedCourse)) {
            throw new ServiceException("Requested course already exists on this faculty");
        }
        try {
            facultyRepository.flush();
            log.info("Course added successfully");
            return mapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error while adding course to  faculty", e);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public FacultyDto deleteCourse(Long facultyId, Long courseId) {
        ServiceValidator.requirePositiveId(facultyId, "Id must be a positive");
        ServiceValidator.requirePositiveId(courseId, "Id must be a positive");
        FacultyEntity requestedEntity = findByIdInner(facultyId);
        CourseEntity requestedCourse = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        Set<CourseEntity> courses = requestedEntity.getCourses();
        if (!courses.remove(requestedCourse)) {
            throw new ServiceException("Requested course does not exist on this faculty");
        }
        try {
            facultyRepository.flush();
            log.info("Course removed from faculty successfully");
            return mapper.map(requestedEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error while removing course from faculty", e);
        }
    }

    @Transactional
    public void remove(Long id) {
        ServiceValidator.requirePositiveId(id, "id must be a positive");
        FacultyEntity entity = findByIdInner(id);
        try {
            facultyRepository.delete(entity);
            facultyRepository.flush();
            log.debug("Faculty deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error while deleting faculty", e);
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public List<FacultyDto> facultiesNotOnRequestedCourse(Long courseId) {
        ServiceValidator.requirePositiveId(courseId, "Course id must not be blank or null");
        return facultyRepository.facultiesNotOnRequestedCourse(courseId).stream().map(mapper::map).toList();
    }
}
