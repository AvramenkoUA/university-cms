package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.mapper.GroupMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    CourseRepository repository;

    @Mock
    CourseMapper courseMapper;

    @Mock
    FacultyMapper facultyMapper;

    @Mock
    GroupMapper groupMapper;

    @InjectMocks
    CourseService service;

    @Test
    void shouldCreateCourse_whenValidDataProvided() {
        String name = "Java";
        String description = "Java course";

        CourseEntity entity = new CourseEntity(name, description);

        CourseDto dto = CourseDto.builder()
            .name(name)
            .description(description)
            .build();

        when(repository.existsByName(name)).thenReturn(false);
        when(repository.saveAndFlush(any(CourseEntity.class))).thenReturn(entity);
        when(courseMapper.map(entity)).thenReturn(dto);

        CourseDto result = service.create(name, description);

        assertEquals(name, result.getName());
        assertEquals(description, result.getDescription());

        verify(repository).existsByName(name);
        verify(repository).saveAndFlush(any(CourseEntity.class));
        verify(courseMapper).map(entity);
    }

    @Test
    void create_shouldThrowServiceException_whenNameIsBlank() {
        String name = "";
        String description = "Java course";

        assertThrows(
            ServiceException.class,
            () -> service.create(name, description)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void create_shouldThrowServiceException_whenDescriptionIsBlank() {
        String name = "Java";
        String description = "";

        assertThrows(
            ServiceException.class,
            () -> service.create(name, description)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void create_shouldThrowServiceException_whenCourseWithSameNameExists() {
        String name = "Java";
        String description = "Java course";

        when(repository.existsByName(name)).thenReturn(true);

        assertThrows(
            ServiceException.class,
            () -> service.create(name, description)
        );

        verify(repository).existsByName(name);
        verify(repository, never()).saveAndFlush(any());
        verifyNoInteractions(courseMapper);
    }

    @Test
    void create_shouldThrowServiceException_whenDatabaseThrowsException() {
        String name = "Java";
        String description = "Java course";

        when(repository.existsByName(name)).thenReturn(false);

        when(repository.saveAndFlush(any(CourseEntity.class)))
            .thenThrow(DataIntegrityViolationException.class);

        assertThrows(
            ServiceException.class,
            () -> service.create(name, description)
        );

        verify(repository).existsByName(name);
        verify(repository).saveAndFlush(any(CourseEntity.class));
        verifyNoInteractions(courseMapper);
    }

    @Test
    void shouldFindCourseById_whenValidIdProvided() {
        Long id = 1L;
        String name = "Java";
        String description = "Java course";

        CourseEntity entity = new CourseEntity(name, description);

        CourseDto dto = CourseDto.builder()
            .id(id)
            .name(name)
            .description(description)
            .build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(courseMapper.map(entity)).thenReturn(dto);

        CourseDto result = service.findById(id);

        assertEquals(id, result.getId());
        assertEquals(name, result.getName());
        assertEquals(description, result.getDescription());

        verify(repository).findById(id);
        verify(courseMapper).map(entity);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void findById_shouldThrowServiceException_whenInvalidIdProvided(Long id) {

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void findById_shouldThrowServiceException_whenCourseNotFound() {
        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verify(repository).findById(id);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void shouldLoadCourseWithFacultiesAndGroups_whenValidDataProvided() {

        Long courseId = 1L;
        Long facultyId = 1L;
        Long groupId = 1L;
        CourseEntity requestedCourse = new CourseEntity(courseId,"test name", "test description");
         FacultyEntity facultyEntity = new FacultyEntity(facultyId, "test faculty Name",
            "test faculty description");
        FacultyDto facultyDto = FacultyDto.builder().id(facultyEntity.getId()).name(facultyEntity.getName())
            .description(facultyEntity.getDescription()).build();
        List<FacultyDto> listFaculties = List.of(facultyDto);
        GroupEntity groupEntity = new GroupEntity(groupId, "test group name", facultyEntity);
        GroupDto groupDto = GroupDto.builder().id(groupEntity.getId()).name(groupEntity.getName()).build();
        List<GroupDto> listGroups = List.of(groupDto);
        CourseDto courseDto = CourseDto.builder().id(requestedCourse.getId()).faculties(listFaculties).groups(listGroups)
            .name(requestedCourse.getName())
            .description(requestedCourse.getDescription()).build();
        requestedCourse.getFaculties().add(facultyEntity);
        requestedCourse.getGroups().add(groupEntity);
        when(repository.findByIdWithFaculties(courseId)).thenReturn(Optional.of(requestedCourse));
        when(facultyMapper.map(facultyEntity)).thenReturn(facultyDto);
        when(repository.findByIdWithGroups(courseId)).thenReturn(Optional.of(requestedCourse));
        when(groupMapper.map(groupEntity)).thenReturn(groupDto);
        when(courseMapper.mapWithFacultiesAnGroups(requestedCourse, listFaculties, listGroups)).thenReturn(courseDto);
        CourseDto requestedCourseDto = service.findByIdWithFacultiesAndGroups(courseId);
        assertEquals(courseId, requestedCourseDto.getId());
        assertEquals(facultyId, requestedCourseDto.getFaculties().getFirst().getId());
        assertEquals(groupId, requestedCourseDto.getGroups().getFirst().getId());
    }

    @Test
    void shouldUpdateCourseName_whenValidDataProvided() {
        Long id = 1L;
        String oldName = "Java";
        String newName = "Advanced Java";
        String description = "Java course";

        CourseEntity entity = new CourseEntity(oldName, description);

        CourseDto dto = CourseDto.builder()
            .id(id)
            .name(newName)
            .description(description)
            .build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByName(newName)).thenReturn(false);
        when(courseMapper.map(entity)).thenReturn(dto);

        CourseDto result = service.updateName(id, newName);

        assertEquals(newName, entity.getName());
        assertEquals(newName, result.getName());

        verify(repository).findById(id);
        verify(repository).existsByName(newName);
        verify(repository).flush();
        verify(courseMapper).map(entity);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void updateName_shouldThrowServiceException_whenInvalidIdProvided(Long id) {

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, "Java")
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateName_shouldThrowServiceException_whenNameIsBlank() {
        Long id = 1L;
        String name = "";

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, name)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateName_shouldThrowServiceException_whenCourseNotFound() {
        Long id = 1L;
        String newName = "Advanced Java";

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );

        verify(repository).findById(id);
        verify(repository, never()).existsByName(anyString());
        verify(repository, never()).flush();
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateName_shouldThrowServiceException_whenNameAlreadyExists() {
        Long id = 1L;
        String oldName = "Java";
        String newName = "Spring";

        CourseEntity entity =
            new CourseEntity(oldName, "description");

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByName(newName)).thenReturn(true);

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );

        assertEquals(oldName, entity.getName());

        verify(repository).findById(id);
        verify(repository).existsByName(newName);
        verify(repository, never()).flush();
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateName_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;
        String newName = "Advanced Java";

        CourseEntity entity =
            new CourseEntity("Java", "description");

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(repository.existsByName(newName)).thenReturn(false);

        doThrow(DataIntegrityViolationException.class)
            .when(repository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );

        verify(repository).findById(id);
        verify(repository).existsByName(newName);
        verify(repository).flush();
        verifyNoInteractions(courseMapper);
    }

    @Test
    void shouldUpdateCourseDescription_whenValidDataProvided() {
        Long id = 1L;
        String name = "Java";
        String oldDescription = "Old description";
        String newDescription = "New description";

        CourseEntity entity =
            new CourseEntity(name, oldDescription);

        CourseDto dto = CourseDto.builder()
            .id(id)
            .name(name)
            .description(newDescription)
            .build();

        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(courseMapper.map(entity)).thenReturn(dto);

        CourseDto result =
            service.updateDescription(id, newDescription);

        assertEquals(newDescription, entity.getDescription());
        assertEquals(newDescription, result.getDescription());

        verify(repository).findById(id);
        verify(repository).flush();
        verify(courseMapper).map(entity);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void updateDescription_shouldThrowServiceException_whenInvalidIdProvided(Long id) {

        assertThrows(
            ServiceException.class,
            () -> service.updateDescription(id, "new description")
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateDescription_shouldThrowServiceException_whenDescriptionIsBlank() {
        Long id = 1L;
        String description = "";

        assertThrows(
            ServiceException.class,
            () -> service.updateDescription(id, description)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(courseMapper);
    }

    @Test
    void updateDescription_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;
        String newDescription = "New description";

        CourseEntity entity =
            new CourseEntity("Java", "Old description");

        when(repository.findById(id)).thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(repository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateDescription(id, newDescription)
        );

        verify(repository).findById(id);
        verify(repository).flush();
        verifyNoInteractions(courseMapper);
    }

    @Test
    void shouldDeleteCourse_whenValidIdProvided() {
        Long id = 1L;

        CourseEntity entity =
            new CourseEntity("Java", "Java course");

        when(repository.findById(id)).thenReturn(Optional.of(entity));

        service.delete(id);

        verify(repository).findById(id);
        verify(repository).delete(entity);
        verify(repository).flush();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0, -34})
    void delete_shouldThrowServiceException_whenInvalidIdProvided(Long id) {

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void delete_shouldThrowServiceException_whenCourseNotFound() {
        Long id = 1L;

        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(repository).findById(id);
        verify(repository, never()).delete(any());
        verify(repository, never()).flush();
    }

    @Test
    void delete_shouldThrowServiceException_whenDeleteThrowsDatabaseException() {
        Long id = 1L;

        CourseEntity entity =
            new CourseEntity("Java", "Java course");

        when(repository.findById(id)).thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(repository)
            .delete(entity);

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(repository).findById(id);
        verify(repository).delete(entity);
        verify(repository, never()).flush();
    }

    @Test
    void delete_shouldThrowServiceException_whenFlushThrowsDatabaseException() {
        Long id = 1L;

        CourseEntity entity =
            new CourseEntity("Java", "Java course");

        when(repository.findById(id)).thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(repository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.delete(id)
        );

        verify(repository).findById(id);
        verify(repository).delete(entity);
        verify(repository).flush();
    }


}
