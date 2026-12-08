package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.TeacherRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.mapper.TeacherMapper;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private static final Logger log = LoggerFactory.getLogger(TeacherService.class);

    public TeacherService(TeacherRepository teacherRepository, CourseRepository courseRepository,
                          UserRepository userRepository, TeacherMapper teacherMapper, CourseMapper courseMapper,
                          UserMapper userMapper) {
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.teacherMapper = teacherMapper;
        this.courseMapper = courseMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public TeacherDto create(String firstName, String lastName, String login, String password, Long courseId) {
        ServiceValidator.requireValidString(firstName, "First name should not be blank");
        ServiceValidator.requireValidString(lastName, "Last name should not be blank");
        ServiceValidator.requireValidString(login, "login should not be blank");
        ServiceValidator.requireValidString(password, "password name should not be blank");
        ServiceValidator.requirePositiveId(courseId, "Course id must not be blank or null");
        if (userRepository.existsByLogin(login)) {
            throw new ServiceException("Teacher with the same login already exists");
        }
        CourseEntity courseEntity = courseRepository.findById(courseId).orElseThrow(() ->
            new ServiceException("Course not found"));
        try {
            UserEntity newUser = userRepository.saveAndFlush(
                new UserEntity(firstName, lastName, login, password));
            log.info("New User created successfully");
            TeacherEntity entity = teacherRepository.saveAndFlush(new TeacherEntity(courseEntity, newUser));
            log.info("new Teacher created successfully");
            return teacherMapper.mapWithUser(entity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("database error due to a teacher creation", e);
        }
    }

    @Transactional
    public List<TeacherDto> allTeachers() {
        try {
            return teacherRepository.allTeachersWithCoursesAndUsers().stream().map(
                teacher -> teacherMapper.mapWithCoursesAndUser(teacher,
                    courseMapper.map(teacher.getCourse()), userMapper.map(teacher.getUser()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Teachers not loaded due to database error", e);
        }
    }

    private TeacherEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Teacher id must not be blank or null");
        return teacherRepository.findById(id).orElseThrow(() ->
            new ServiceException("Teacher not found"));
    }

    private TeacherEntity findByIdWithUserInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Teacher id must not be blank or null");
        return teacherRepository.findByIdWithUser(id).orElseThrow(() ->
            new ServiceException("Teacher not found"));
    }

    @Transactional(readOnly = true)
    public TeacherDto findById(Long id) {
        TeacherEntity entity = findByIdWithUserInner(id);
        return teacherMapper.mapWithUser(entity);
    }

    @Transactional
    public TeacherDto updateFirstName(Long id, String firstName) {
        ServiceValidator.requireValidString(firstName, "Teacher name must not be blank");
        TeacherEntity teacherEntity = findByIdWithUserInner(id);
        teacherEntity.getUser().setFirstName(firstName);
        try {
            teacherRepository.flush();
            log.info("Teacher name updated successfully");
            return teacherMapper.mapWithUser(teacherEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Teacher name not updated due to a database exception", e);
        }
    }

    @Transactional
    public TeacherDto updateLastName(Long id, String lastName) {
        ServiceValidator.requireValidString(lastName, "last name must not be a blank");
        TeacherEntity requestedEntity = findByIdWithUserInner(id);
        requestedEntity.getUser().setLastName(lastName);
        try {
            teacherRepository.flush();
            log.info("last name updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating teacher last name", e);
        }
        return teacherMapper.mapWithUser(requestedEntity);
    }

    @Transactional
    public TeacherDto updateCourse(Long teacherId, Long courseId) {
        ServiceValidator.requirePositiveId(courseId, "Id must be a positive");
        TeacherEntity teacherEntity = findByIdInner(teacherId);
        CourseEntity requestedCourse = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        if (teacherEntity.getCourse().getId() != null
            && teacherEntity.getCourse().getId().equals(courseId)) {
            throw new ServiceException("Teacher already belongs to course: " + courseId);
        }
        teacherEntity.setCourse(requestedCourse);
        try {
            teacherRepository.flush();
            log.info("Course updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating course", e);
        }
        CourseDto courseDto = courseMapper.map(requestedCourse);
        return teacherMapper.mapWithCourse(teacherEntity, courseDto);
    }

    @Transactional
    public void delete(Long id) {
        TeacherEntity entity = findByIdInner(id);
        try {
            teacherRepository.delete(entity);
            teacherRepository.flush();
            log.info("Teacher deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Teacher not deleted due to a database exception", e);
        }
    }
}
