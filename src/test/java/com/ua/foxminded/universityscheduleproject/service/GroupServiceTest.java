package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.FacultyRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.GroupRepository;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GroupServiceTest {

    @Mock
    GroupRepository groupRepository;

    @Mock
    FacultyRepository facultyRepository;

    @Mock
    CourseRepository courseRepository;

    GroupMapper groupMapper = new GroupMapper();
    FacultyMapper facultyMapper = new FacultyMapper();

    GroupService service;

    @BeforeEach
    void setUp() {
        service = new GroupService(
            groupRepository,
            facultyRepository,
            courseRepository,
            groupMapper,
            facultyMapper
        );
    }

    @Test
    void shouldCreateNewGroup_whenValidDataProvided() {
        Long facultyId = 1L;
        String facultyName = "test faculty";
        String facultyDescription = "test description";
        String groupName = "AA-11";

        FacultyEntity faculty =
            new FacultyEntity(facultyId, facultyName, facultyDescription);

        when(facultyRepository.findWithGroup(facultyId))
            .thenReturn(Optional.of(faculty));

        GroupDto dto = service.create(groupName, facultyId);

        assertEquals(groupName, dto.getName());

        verify(facultyRepository).findWithGroup(facultyId);
        verify(groupRepository).saveAndFlush(any(GroupEntity.class));
    }

    @Test
    void shouldThrowServiceException_whenCreateGroupNameIsBlank() {
        Long facultyId = 1L;
        String blankName = "";

        assertThrows(
            ServiceException.class,
            () -> service.create(blankName, facultyId)
        );

        verifyNoInteractions(groupRepository);
        verifyNoInteractions(facultyRepository);
    }

    @Test
    void shouldThrowServiceException_whenCreateFacultyIdIsInvalid() {
        Long facultyId = -1L;
        String groupName = "AA-11";

        assertThrows(
            ServiceException.class,
            () -> service.create(groupName, facultyId)
        );

        verifyNoInteractions(groupRepository);
        verifyNoInteractions(facultyRepository);
    }

    @Test
    void create_shouldThrowServiceException_whenFacultyNotFound() {
        Long facultyId = 1L;
        String groupName = "AA-11";

        when(facultyRepository.findWithGroup(facultyId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.create(groupName, facultyId)
        );

        verify(facultyRepository).findWithGroup(facultyId);
        verifyNoInteractions(groupRepository);
    }

    @Test
    void create_shouldThrowServiceException_whenGroupAlreadyExistsOnFaculty() {
        Long facultyId = 1L;
        String groupName = "AA-11";

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "test faculty", "description");

        GroupEntity existingGroup =
            new GroupEntity(groupName, faculty);

        faculty.getGroups().add(existingGroup);

        when(facultyRepository.findWithGroup(facultyId))
            .thenReturn(Optional.of(faculty));
        when(groupRepository.existsByName(groupName))
            .thenReturn(true);

        assertThrows(
            ServiceException.class,
            () -> service.create(groupName, facultyId)
        );

        verify(facultyRepository).findWithGroup(facultyId);
    }

    @Test
    void create_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long facultyId = 1L;
        String groupName = "AA-11";

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "test faculty", "description");

        when(facultyRepository.findWithGroup(facultyId))
            .thenReturn(Optional.of(faculty));

        when(groupRepository.saveAndFlush(any(GroupEntity.class)))
            .thenThrow(DataIntegrityViolationException.class);

        assertThrows(
            ServiceException.class,
            () -> service.create(groupName, facultyId)
        );

        verify(facultyRepository).findWithGroup(facultyId);
        verify(groupRepository).saveAndFlush(any(GroupEntity.class));
    }


    @Test
    void shouldFindGroupById_whenValidDataProvided() {
        Long id = 1L;
        String groupName = "AA-11";

        GroupEntity entity = new GroupEntity(id, groupName, null);

        when(groupRepository.findById(id))
            .thenReturn(Optional.of(entity));

        GroupDto dto = service.findById(id);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(groupRepository).findById(id);
    }

    @Test
    void findById_shouldThrowServiceException_whenIdIsNull() {
        Long id = null;

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verifyNoInteractions(groupRepository);
    }

    @Test
    void findById_shouldThrowServiceException_whenIdIsNegative() {
        Long id = -10L;

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verifyNoInteractions(groupRepository);
    }

    @Test
    void findById_shouldThrowServiceException_whenGroupNotFound() {
        Long id = 1L;

        when(groupRepository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verify(groupRepository).findById(id);
    }

    @Test
    void shouldUpdateGroupName_whenValidDataProvided() {
        Long id = 1L;
        String oldName = "AA-11";
        String newName = "BB-22";

        GroupEntity entity =
            new GroupEntity(id, oldName, null);

        when(groupRepository.findById(id))
            .thenReturn(Optional.of(entity));

        when(groupRepository.existsByName(newName))
            .thenReturn(false);

        GroupDto dto = service.updateName(id, newName);

        assertEquals(id, dto.getId());
        assertEquals(newName, dto.getName());

        verify(groupRepository).findById(id);
        verify(groupRepository).flush();
    }

    @Test
    void updateName_shouldThrowServiceException_whenNameAlreadyExists() {
        Long id = 1L;
        String oldName = "AA-11";
        String newName = "BB-22";
        GroupEntity requestedGroup =
            new GroupEntity(id, oldName, null);
        when(groupRepository.findById(id)).thenReturn(Optional.of(requestedGroup));
        when(groupRepository.existsByName(newName)).thenReturn(true);
        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );
        verify(groupRepository, never()).flush();
    }

    @Test
    void updateName_shouldThrowServiceException_whenFlushThrowsDatabaseException() {
        Long id = 1L;
        String newName = "BB-22";

        GroupEntity entity =
            new GroupEntity(id, "AA-11", null);

        when(groupRepository.findById(id))
            .thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(groupRepository).flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );

        verify(groupRepository).findById(id);
        verify(groupRepository).flush();
    }

    @Test
    void shouldUpdateFaculty_whenValidDataProvided() {
        Long groupId = 1L;
        Long oldFacultyId = 10L;
        Long newFacultyId = 20L;

        FacultyEntity oldFaculty =
            new FacultyEntity(oldFacultyId, "old faculty", "description");

        FacultyEntity newFaculty =
            new FacultyEntity(newFacultyId, "new faculty", "description");

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", oldFaculty);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(facultyRepository.findById(newFacultyId))
            .thenReturn(Optional.of(newFaculty));

        GroupDto dto = service.updateFaculty(groupId, newFacultyId);

        assertEquals(groupId, dto.getId());
        assertEquals(newFacultyId, group.getFaculty().getId());

        verify(groupRepository).findById(groupId);
        verify(facultyRepository).findById(newFacultyId);
        verify(groupRepository).flush();
    }

    @Test
    void updateFaculty_shouldThrowServiceException_whenFacultyNotFound() {
        Long groupId = 1L;
        Long facultyId = 20L;

        FacultyEntity oldFaculty =
            new FacultyEntity(10L, "old faculty", "description");

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", oldFaculty);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.updateFaculty(groupId, facultyId)
        );

        verify(groupRepository).findById(groupId);
        verify(facultyRepository).findById(facultyId);
        verify(groupRepository, never()).flush();
    }

    @Test
    void updateFaculty_shouldThrowServiceException_whenGroupAlreadyOnFaculty() {
        Long groupId = 1L;
        Long facultyId = 10L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", faculty);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        assertThrows(
            ServiceException.class,
            () -> service.updateFaculty(groupId, facultyId)
        );

        verify(groupRepository).findById(groupId);
        verify(facultyRepository).findById(facultyId);
        verify(groupRepository, never()).flush();
    }

    @Test
    void updateFaculty_shouldThrowServiceException_whenSameGroupNameExistsOnFaculty() {
        Long groupId = 1L;

        FacultyEntity oldFaculty =
            new FacultyEntity(10L, "old faculty", "description");

        FacultyEntity newFaculty =
            new FacultyEntity(20L, "new faculty", "description");

        GroupEntity requestedGroup =
            new GroupEntity(groupId, "AA-11", oldFaculty);

        GroupEntity existingGroup =
            new GroupEntity(2L, "AA-11", newFaculty);

        newFaculty.getGroups().add(existingGroup);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(requestedGroup));

        when(facultyRepository.findById(20L))
            .thenReturn(Optional.of(newFaculty));

        when(groupRepository.existsGroupByNameOnRequestedFaculty(20L, "AA-11")).thenReturn(true);

        assertThrows(
            ServiceException.class,
            () -> service.updateFaculty(groupId, 20L)
        );

        verify(groupRepository).findById(groupId);
        verify(facultyRepository).findById(20L);
        verify(groupRepository, never()).flush();
    }

    @Test
    void updateFaculty_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long groupId = 1L;

        FacultyEntity oldFaculty =
            new FacultyEntity(10L, "old faculty", "description");

        FacultyEntity newFaculty =
            new FacultyEntity(20L, "new faculty", "description");

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", oldFaculty);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(facultyRepository.findById(20L))
            .thenReturn(Optional.of(newFaculty));

        doThrow(DataIntegrityViolationException.class)
            .when(groupRepository).flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateFaculty(groupId, 20L)
        );

        verify(groupRepository).flush();
    }

    @Test
    void shouldAddCourse_whenValidDataProvided() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        service.addCourse(groupId, courseId);

        assertTrue(group.getCourses().contains(course));

        verify(groupRepository).findById(groupId);
        verify(courseRepository).findById(courseId);
        verify(groupRepository).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenCourseNotFound() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(groupId, courseId)
        );

        verify(groupRepository).findById(groupId);
        verify(courseRepository).findById(courseId);
        verify(groupRepository, never()).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenCourseAlreadyAssigned() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        group.getCourses().add(course);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(groupId, courseId)
        );

        verify(groupRepository, never()).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        doThrow(DataIntegrityViolationException.class)
            .when(groupRepository).flush();

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(groupId, courseId)
        );

        verify(groupRepository).flush();
    }

    @Test
    void shouldDeleteCourse_whenValidDataProvided() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        group.getCourses().add(course);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        service.deleteCourse(groupId, courseId);

        assertFalse(group.getCourses().contains(course));

        verify(groupRepository).findById(groupId);
        verify(courseRepository).findById(courseId);
        verify(groupRepository).flush();
    }

    @Test
    void deleteCourse_shouldThrowServiceException_whenCourseNotAssigned() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        assertThrows(
            ServiceException.class,
            () -> service.deleteCourse(groupId, courseId)
        );

        verify(groupRepository, never()).flush();
    }

    @Test
    void deleteCourse_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long groupId = 1L;
        Long courseId = 2L;

        GroupEntity group =
            new GroupEntity(groupId, "AA-11", null);

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        group.getCourses().add(course);

        when(groupRepository.findById(groupId))
            .thenReturn(Optional.of(group));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        doThrow(DataIntegrityViolationException.class)
            .when(groupRepository).flush();

        assertThrows(
            ServiceException.class,
            () -> service.deleteCourse(groupId, courseId)
        );

        verify(groupRepository).flush();
    }

    @Test
    void shouldDeleteGroup_whenValidDataProvided() {
        Long id = 1L;

        GroupEntity entity =
            new GroupEntity(id, "AA-11", null);

        when(groupRepository.findById(id))
            .thenReturn(Optional.of(entity));

        service.delete(id);

        verify(groupRepository).findById(id);
        verify(groupRepository).delete(entity);
        verify(groupRepository).flush();
    }

    @Test
    void delete_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;

        GroupEntity entity =
            new GroupEntity(id, "AA-11", null);

        when(groupRepository.findById(id))
            .thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(groupRepository).delete(entity);

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(groupRepository).findById(id);
        verify(groupRepository).delete(entity);
        verifyNoMoreInteractions(groupRepository);
    }
}
