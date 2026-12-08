package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.FacultyRepository;
import com.ua.foxminded.universityscheduleproject.mapper.FacultyMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.FacultyEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.GroupEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacultyServiceTest {

    @Mock
    FacultyRepository facultyRepository;

    @Mock
    CourseRepository courseRepository;

    FacultyMapper mapper = new FacultyMapper();

    FacultyService service;

    @BeforeEach
    void setUp() {
        service = new FacultyService(
            facultyRepository,
            courseRepository,
            mapper
        );
    }

    @Test
    void shouldCreateNewFaculty_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String description = "test description";

        FacultyEntity entity =
            new FacultyEntity(id, name, description);

        when(facultyRepository.saveAndFlush(any(FacultyEntity.class)))
            .thenReturn(entity);

        FacultyDto dto = service.create(name, description);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());
        assertEquals(entity.getDescription(), dto.getDescription());

        verify(facultyRepository)
            .saveAndFlush(any(FacultyEntity.class));
    }

    @Test
    void shouldThrowServiceException_whenCreateNameIsBlank() {
        String blankName = "";
        String description = "test description";

        assertThrows(
            ServiceException.class,
            () -> service.create(blankName, description)
        );

        verifyNoInteractions(facultyRepository);
        verifyNoInteractions(courseRepository);
    }

    @Test
    void shouldThrowServiceException_whenCreateDescriptionIsBlank() {
        String name = "test name";
        String blankDescription = "";

        assertThrows(
            ServiceException.class,
            () -> service.create(name, blankDescription)
        );

        verifyNoInteractions(facultyRepository);
        verifyNoInteractions(courseRepository);
    }

    @Test
    void create_shouldThrowServiceException_whenDatabaseThrowsException() {
        String name = "test name";
        String description = "test description";

        when(facultyRepository.saveAndFlush(any(FacultyEntity.class)))
            .thenThrow(DataIntegrityViolationException.class);

        assertThrows(
            ServiceException.class,
            () -> service.create(name, description)
        );

        verify(facultyRepository)
            .saveAndFlush(any(FacultyEntity.class));
    }

    @Test
    void shouldFindFacultyById_whenValidDataProvided() {
        Long id = 1L;
        String name = "test name";
        String description = "test description";

        FacultyEntity entity =
            new FacultyEntity(id, name, description);

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        FacultyDto dto = service.findById(id);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(facultyRepository).findById(id);
    }

    @Test
    void findById_shouldThrowServiceException_whenIdIsNull() {
        Long id = null;

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verifyNoInteractions(facultyRepository);
    }

    @Test
    void findById_shouldThrowServiceException_whenIdIsNegative() {
        Long id = -10L;

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verifyNoInteractions(facultyRepository);
    }

    @Test
    void findById_shouldThrowServiceException_whenFacultyNotFound() {
        Long id = 1L;

        when(facultyRepository.findById(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findById(id)
        );

        verify(facultyRepository).findById(id);
    }

    @Test
    void shouldFindFacultyWithCourses_whenValidDataProvided() {
        Long id = 1L;

        FacultyEntity entity =
            new FacultyEntity(id, "test faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        entity.getCourses().add(course);

        when(facultyRepository.findWithCourses(id))
            .thenReturn(Optional.of(entity));

        FacultyDto dto = service.findWithCoursesById(id);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(facultyRepository).findWithCourses(id);
    }

    @Test
    void findWithCourses_shouldThrowServiceException_whenFacultyNotFound() {
        Long id = 1L;

        when(facultyRepository.findWithCourses(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findWithCoursesById(id)
        );

        verify(facultyRepository).findWithCourses(id);
    }

    @Test
    void shouldFindFacultyWithGroups_whenValidDataProvided() {
        Long id = 1L;

        FacultyEntity entity =
            new FacultyEntity(id, "test faculty", "description");

        GroupEntity group =
            new GroupEntity("AA-11", entity);

        entity.getGroups().add(group);

        when(facultyRepository.findWithGroup(id))
            .thenReturn(Optional.of(entity));

        FacultyDto dto = service.findWithGroupsById(id);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(entity.getName(), dto.getName());

        verify(facultyRepository).findWithGroup(id);
    }

    @Test
    void findWithGroups_shouldThrowServiceException_whenFacultyNotFound() {
        Long id = 1L;

        when(facultyRepository.findWithGroup(id))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.findWithGroupsById(id)
        );

        verify(facultyRepository).findWithGroup(id);
    }

    @Test
    void shouldUpdateFacultyName_whenValidDataProvided() {
        Long id = 1L;
        String oldName = "old name";
        String newName = "new name";

        FacultyEntity entity =
            new FacultyEntity(id, oldName, "description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        FacultyDto dto = service.updateName(id, newName);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(newName, dto.getName());

        verify(facultyRepository).findById(id);
        verify(facultyRepository).flush();
    }

    @Test
    void updateName_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;
        String newName = "new name";

        FacultyEntity entity =
            new FacultyEntity(id, "old name", "description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(facultyRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateName(id, newName)
        );

        verify(facultyRepository).findById(id);
        verify(facultyRepository).flush();
    }

    @Test
    void shouldUpdateFacultyDescription_whenValidDataProvided() {
        Long id = 1L;
        String newDescription = "new description";

        FacultyEntity entity =
            new FacultyEntity(id, "test name", "old description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        FacultyDto dto =
            service.updateDescription(id, newDescription);

        assertEquals(entity.getId(), dto.getId());
        assertEquals(newDescription, dto.getDescription());

        verify(facultyRepository).findById(id);
        verify(facultyRepository).flush();
    }

    @Test
    void updateDescription_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;
        String newDescription = "new description";

        FacultyEntity entity =
            new FacultyEntity(id, "test name", "old description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(facultyRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.updateDescription(id, newDescription)
        );

        verify(facultyRepository).findById(id);
        verify(facultyRepository).flush();
    }

    @Test
    void shouldAddCourse_whenValidDataProvided() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        service.addCourse(facultyId, courseId);

        assertTrue(faculty.getCourses().contains(course));

        verify(facultyRepository).findById(facultyId);
        verify(courseRepository).findById(courseId);
        verify(facultyRepository).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenCourseNotFound() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(facultyId, courseId)
        );

        verify(facultyRepository).findById(facultyId);
        verify(courseRepository).findById(courseId);
        verify(facultyRepository, never()).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenCourseAlreadyExistsOnFaculty() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        faculty.getCourses().add(course);

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(facultyId, courseId)
        );

        verify(facultyRepository, never()).flush();
    }

    @Test
    void addCourse_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        doThrow(DataIntegrityViolationException.class)
            .when(facultyRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.addCourse(facultyId, courseId)
        );

        verify(facultyRepository).flush();
    }

    @Test
    void shouldDeleteCourse_whenValidDataProvided() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        faculty.getCourses().add(course);

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        service.deleteCourse(facultyId, courseId);

        assertFalse(faculty.getCourses().contains(course));

        verify(facultyRepository).findById(facultyId);
        verify(courseRepository).findById(courseId);
        verify(facultyRepository).flush();
    }

    @Test
    void deleteCourse_shouldThrowServiceException_whenCourseNotFound() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.empty());

        assertThrows(
            ServiceException.class,
            () -> service.deleteCourse(facultyId, courseId)
        );

        verify(courseRepository).findById(courseId);
        verify(facultyRepository, never()).flush();
    }

    @Test
    void deleteCourse_shouldThrowServiceException_whenCourseDoesNotExistOnFaculty() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        assertThrows(
            ServiceException.class,
            () -> service.deleteCourse(facultyId, courseId)
        );

        verify(facultyRepository, never()).flush();
    }

    @Test
    void deleteCourse_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long facultyId = 1L;
        Long courseId = 2L;

        FacultyEntity faculty =
            new FacultyEntity(facultyId, "faculty", "description");

        CourseEntity course =
            new CourseEntity("Java", "Java course");

        faculty.getCourses().add(course);

        when(facultyRepository.findById(facultyId))
            .thenReturn(Optional.of(faculty));

        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

        doThrow(DataIntegrityViolationException.class)
            .when(facultyRepository)
            .flush();

        assertThrows(
            ServiceException.class,
            () -> service.deleteCourse(facultyId, courseId)
        );

        verify(facultyRepository).flush();
    }

    @Test
    void shouldDeleteFaculty_whenValidDataProvided() {
        Long id = 1L;

        FacultyEntity entity =
            new FacultyEntity(id, "faculty", "description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        service.remove(id);

        verify(facultyRepository).findById(id);
        verify(facultyRepository).delete(entity);
        verify(facultyRepository).flush();
    }

    @Test
    void remove_shouldThrowServiceException_whenDatabaseThrowsException() {
        Long id = 1L;

        FacultyEntity entity =
            new FacultyEntity(id, "faculty", "description");

        when(facultyRepository.findById(id))
            .thenReturn(Optional.of(entity));

        doThrow(DataIntegrityViolationException.class)
            .when(facultyRepository)
            .delete(entity);

        assertThrows(
            ServiceException.class,
            () -> service.remove(id)
        );

        verify(facultyRepository).findById(id);
        verify(facultyRepository).delete(entity);
        verifyNoMoreInteractions(facultyRepository);
    }
}
