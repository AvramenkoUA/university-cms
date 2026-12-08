package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.FacultyRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.GroupRepository;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final GroupMapper groupMapper;
    private final FacultyMapper facultyMapper;
    private static final Logger log = LoggerFactory.getLogger(GroupService.class);

    public GroupService(GroupRepository groupRepository, FacultyRepository facultyRepository,
                        CourseRepository courseRepository, GroupMapper groupMapper, FacultyMapper facultyMapper) {
        this.groupRepository = groupRepository;
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.groupMapper = groupMapper;
        this.facultyMapper = facultyMapper;
    }

    @Transactional
    public GroupDto create(String name, Long facultyId) {
        ServiceValidator.requireValidString(name, "Group name must not be blank");
        ServiceValidator.requirePositiveId(facultyId, "Faculty id must not be blank or null");
        FacultyEntity requestedFaculty = facultyRepository.findWithGroup(facultyId).orElseThrow(() ->
            new ServiceException("Faculty not found"));
        if (groupRepository.existsByName(name)) {
            throw new ServiceException("Group with the same name already exists");
        }
        GroupEntity createdGroup = new GroupEntity(name, requestedFaculty);
        try {
            groupRepository.saveAndFlush(createdGroup);
            log.info("New Group created successfully");
            return groupMapper.map(createdGroup);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group not created due to a database exception", e);
        }
    }

    @Transactional
    public List<GroupDto> allGroups() {
        try {
            return groupRepository.allGroupsWithFaculties().stream().map(groupEntity ->
                groupMapper.mapWithFaculty(groupEntity, facultyMapper.map(groupEntity.getFaculty()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Groups not loaded fue to database exception ", e);
        }
    }

    private GroupEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Group id must not be blank or null");
        GroupEntity entity = groupRepository.findById(id).orElseThrow(() ->
            new ServiceException("Group not found"));
        log.debug("requested group found successfully");
        return entity;
    }

    @Transactional(readOnly = true)
    public GroupDto findById(Long id) {
        GroupEntity entity = findByIdInner(id);
        return groupMapper.map(entity);
    }

    @Transactional
    public GroupDto updateName(Long groupId, String name) {
        ServiceValidator.requirePositiveId(groupId, "Group id must not be blank or null");
        ServiceValidator.requireValidString(name, "Group name must not be blank");
        GroupEntity groupEntity = findByIdInner(groupId);
        if (groupRepository.existsByName(name)) {
            throw new ServiceException("Group with the same name already exists");
        }
        groupEntity.setName(name);
        try {
            groupRepository.flush();
            log.debug("Group name updated successfully");
            return groupMapper.map(groupEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group name not updated due to a database exception", e);
        }
    }

    @Transactional
    public GroupDto updateFaculty(Long groupId, Long facultyId) {
        ServiceValidator.requirePositiveId(groupId, "Group id must not be blank or null");
        ServiceValidator.requirePositiveId(facultyId, "Faculty id must not be blank or null");
        GroupEntity groupEntity = findByIdInner(groupId);
        FacultyEntity facultyEntity = facultyRepository.findById(facultyId).orElseThrow(()
            -> new ServiceException("Faculty not found"));
        if (groupRepository.existsGroupByNameOnRequestedFaculty(facultyId, groupEntity.getName())) {
            log.warn("On requested Faculty Group with the same name already exists");
            throw new ServiceException(" On requested Faculty Group with the same name already exists ");
        }
        log.debug("Requested faculty found successfully");
        if (!groupEntity.getFaculty().getId().equals(facultyEntity.getId())) {
            groupEntity.setFaculty(facultyEntity);
        } else {
            log.warn("Group already on requested Faculty");
            throw new ServiceException("Group already on requested Faculty");
        }
        try {
            groupRepository.flush();
            log.info("Group faculty updated successfully");
            return groupMapper.map(groupEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group faculty not updated due to a database exception", e);
        }
    }

    @Transactional
    public GroupDto addCourse(Long groupId, Long courseId) {
        ServiceValidator.requirePositiveId(groupId, "Group id must not be blank or null");
        ServiceValidator.requirePositiveId(courseId, "Course id must not be blank or null");
        GroupEntity groupEntity = findByIdInner(groupId);
        CourseEntity courseEntity = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        Set<CourseEntity> groupsCourses = groupEntity.getCourses();
        if (!groupsCourses.add(courseEntity))
            throw new ServiceException("Course already assigned to this group");
        try {
            groupRepository.flush();
            log.info("Groups courses updated successfully");
            return groupMapper.map(groupEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group courses not updated due to a database exception", e);
        }
    }

    @Transactional
    public GroupDto deleteCourse(Long groupId, Long courseId) {
        ServiceValidator.requirePositiveId(groupId, "Group id must not be blank or null");
        ServiceValidator.requirePositiveId(courseId, "Course id must not be blank or null");
        GroupEntity groupEntity = findByIdInner(groupId);
        CourseEntity courseEntity = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        Set<CourseEntity> groupsCourses = groupEntity.getCourses();
        if (!groupsCourses.remove(courseEntity)) {
            log.warn("Group does not exist on this course");
            throw new ServiceException("Group does not exist on this course");
        }
        try {
            groupRepository.flush();
            log.info("Group courses updated successfully");
            return groupMapper.map(groupEntity);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group courses not updated due to a database exception", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        ServiceValidator.requirePositiveId(id, "Group id must not be blank or null");
        GroupEntity entity = findByIdInner(id);
        try {
            groupRepository.delete(entity);
            groupRepository.flush();
            log.info("Group deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Group not deleted due to a database exception", e);
        }
    }
}
