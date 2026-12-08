package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.mapper.UserMapper;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.GroupRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.StudentRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.mapper.StudentMapper;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.dto.StudentDto;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final StudentMapper studentMapper;
    private final GroupMapper groupMapper;
    private final UserMapper userMapper;
    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    public StudentService(StudentRepository studentRepository, GroupRepository groupRepository, UserRepository userRepository,
                          StudentMapper studentMapper, GroupMapper groupMapper, UserMapper userMapper) {
        this.studentRepository = studentRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.studentMapper = studentMapper;
        this.groupMapper = groupMapper;
        this.userMapper = userMapper;
    }

    @Transactional
    public StudentDto create(String firstName, String lastName, String login, String password, Long groupId) {
        ServiceValidator.requireValidString(firstName, "First name should not be blank");
        ServiceValidator.requireValidString(lastName, "Last name should not be blank");
        ServiceValidator.requireValidString(login, "login should not be blank");
        ServiceValidator.requireValidString(password, "password name should not be blank");
        ServiceValidator.requirePositiveId(groupId, "Group id must not be blank or null");
        if (userRepository.existsByLogin(login)) {
            throw new ServiceException("Student with the same login already exists");
        }
        GroupEntity groupEntity = groupRepository.findById(groupId).orElseThrow(()
            -> new ServiceException("Group not found"));
        try {
            UserEntity user = userRepository.saveAndFlush(new UserEntity(firstName, lastName, login, password));
            log.info("new user created successfully");
            StudentEntity savedStudent = studentRepository.saveAndFlush(new StudentEntity(groupEntity, user));
            log.info("New student saved successfully");
            GroupDto groupDto = groupMapper.map(groupEntity);
            return studentMapper.mapWithGroup(savedStudent, groupDto);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("database error due to a student creation", e);
        }
    }

    @Transactional
    public List<StudentDto> allStudentsWithGroupsAndUsers() {
        try {
            return studentRepository.allStudentsWithGroupsAndUsers().stream()
                .map(student -> studentMapper.mapStudentWithGroupsAndUser(student,
                    groupMapper.map(student.getGroup()), userMapper.map(student.getUser()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Students not loaded due to database exception", e);
        }
    }

    private StudentEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Student id must not be blank or null");
        StudentEntity entity = studentRepository.findById(id).orElseThrow(() ->
            new ServiceException("Student not found"));
        log.info("requested student found successfully");
        return entity;
    }

    private StudentEntity findByIdInnerWithUser(Long id) {
        ServiceValidator.requirePositiveId(id, "Student id must not be blank or null");
        StudentEntity entity = studentRepository.findByIdWithUser(id).orElseThrow(() ->
            new ServiceException("Student not found"));
        log.info("requested student found successfully");
        return entity;
    }

    private StudentEntity findByIdInnerWithUserAndGroup(Long id) {
        ServiceValidator.requirePositiveId(id, "Student id must not be blank or null");
        StudentEntity entity = studentRepository.findByIdWithGroupAndUser(id).orElseThrow(() ->
            new ServiceException("Student not found"));
        log.info("requested student found successfully");
        return entity;
    }

    @Transactional(readOnly = true)
    public StudentDto findById(Long id) {
        StudentEntity entity = findByIdInnerWithUser(id);
        return studentMapper.mapStudentWithUser(entity);
    }

    @Transactional
    public StudentDto updateFirstName(Long id, String firstName) {
        ServiceValidator.requireValidString(firstName, "Student name must not be blank");
        StudentEntity studentEntity = findByIdInnerWithUser(id);
        studentEntity.getUser().setFirstName(firstName);
        try {
            studentRepository.flush();
            log.info("Student name updated successfully");
            return studentMapper.mapStudentWithUser(studentEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Student name not updated due to a database exception", e);
        }
    }

    @Transactional
    public StudentDto updateLastName(Long id, String lastName) {
        ServiceValidator.requireValidString(lastName, "last name must not be a blank");
        StudentEntity requestedEntity = findByIdInnerWithUser(id);
        requestedEntity.getUser().setLastName(lastName);
        try {
            studentRepository.flush();
            log.info("last name updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating student last name", e);
        }
        return studentMapper.mapStudentWithUser(requestedEntity);

    }

    @Transactional
    public StudentDto updateGroup(Long studentId, Long groupId) {
        ServiceValidator.requirePositiveId(groupId, "Id must be a positive");
        StudentEntity studentEntity = findByIdInnerWithUserAndGroup(studentId);
        GroupEntity groupEntity = groupRepository.findById(groupId).orElseThrow(()
            -> new ServiceException("Group not found"));
        GroupDto groupDto = groupMapper.map(groupEntity);
        if (studentEntity.getGroup() != null
            && studentEntity.getGroup().getId().equals(groupId)) {
            throw new ServiceException("Student already belongs to group: " + groupId);
        }
        studentEntity.setGroup(groupEntity);
        try {
            studentRepository.flush();
            log.info("Group updated successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to updating group", e);
        }
        return studentMapper.mapWithGroup(studentEntity, groupDto);
    }


    @Transactional
    public void delete(Long id) {
        StudentEntity entity = findByIdInner(id);
        try {
            studentRepository.delete(entity);
            studentRepository.flush();
            log.info("Student deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Student not deleted due to a database exception", e);
        }
    }
}
