package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.TeacherRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.UserRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.mapper.TeacherMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private TeacherMapper teacherMapper;
    @Mock
    private CourseMapper courseMapper;
    @InjectMocks
    private TeacherService service;

    void shouldCreateTeacher_whenValidDataProvided() {
        String firstName = "John";
        String lastName = "Smith";
        String login = "john.smith";
        String password = "password";
        Long courseId = 1L;
        CourseEntity courseEntity = mock(CourseEntity.class);
        UserEntity userEntity =
            new UserEntity(firstName, lastName, login, password);
        TeacherEntity teacherEntity =
            new TeacherEntity(courseEntity, userEntity);
        TeacherDto expectedDto = mock(TeacherDto.class);
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(courseEntity));
        when(userRepository.saveAndFlush(any(UserEntity.class)))
            .thenReturn(userEntity);
        when(teacherRepository.saveAndFlush(any(TeacherEntity.class)))
            .thenReturn(teacherEntity);
        when(teacherMapper.mapWithUser(teacherEntity))
            .thenReturn(expectedDto);

    TeacherDto result =
            service.create(firstName, lastName, login, password, courseId);

    assertSame(expectedDto, result);
    verify(userRepository).existsByLogin(login);
        verify(courseRepository).findById(courseId);
        verify(userRepository).saveAndFlush(any(UserEntity.class));
        verify(teacherRepository).saveAndFlush(any(TeacherEntity.class));
        verify(teacherMapper).mapWithUser(teacherEntity);
    }
    @Test
    void shouldThrowServiceException_whenLoginAlreadyExists() {
        String login = "john.smith";
        when(userRepository.existsByLogin(login))
            .thenReturn(true);
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                1L
            )
        );
        assertEquals(
            "Teacher with the same login already exists",
            exception.getMessage()
        );
        verify(userRepository).existsByLogin(login);
        verifyNoInteractions(
            courseRepository,
            teacherRepository,
            teacherMapper,
            courseMapper
        );
        verify(userRepository, never())
            .saveAndFlush(any(UserEntity.class));
    }

    @Test
    void shouldThrowServiceException_whenCourseNotFoundDuringCreate() {
        Long courseId = 1L;
        String login = "john.smith";
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                courseId
            )
        );

    assertEquals("Course not found", exception.getMessage());
    verify(userRepository).existsByLogin(login);
        verify(courseRepository).findById(courseId);
        verify(userRepository, never())
            .saveAndFlush(any(UserEntity.class));
        verifyNoInteractions(teacherRepository);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCreate() {
        String login = "john.smith";
        Long courseId = 1L;
        CourseEntity courseEntity = mock(CourseEntity.class);
        when(userRepository.existsByLogin(login))
            .thenReturn(false);
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(courseEntity));
        when(userRepository.saveAndFlush(any(UserEntity.class)))
            .thenThrow(new DataIntegrityViolationException("DB error"));

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "John",
                "Smith",
                login,
                "password",
                courseId
            )
        );

    assertEquals(
            "database error due to a teacher creation",
            exception.getMessage()
        );
    verify(teacherRepository, never())
            .saveAndFlush(any(TeacherEntity.class));
    }

    void shouldReturnTeacher_whenTeacherExists() {
        Long teacherId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(null, user);
        TeacherDto expectedDto = mock(TeacherDto.class);
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.of(teacher));
        when(teacherMapper.mapWithUser(teacher))
            .thenReturn(expectedDto);

    TeacherDto result = service.findById(teacherId);

    assertSame(expectedDto, result);
    verify(teacherRepository).findByIdWithUser(teacherId);
        verify(teacherMapper).mapWithUser(teacher);
    }

    @Test
    void shouldThrowServiceException_whenTeacherNotFound() {
        Long teacherId = 1L;
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.empty());

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.findById(teacherId)
        );

    assertEquals("Teacher not found", exception.getMessage());
    verify(teacherRepository).findByIdWithUser(teacherId);
        verifyNoInteractions(teacherMapper);
    }

    void shouldUpdateFirstName_whenTeacherExists() {
        Long teacherId = 1L;
        String newFirstName = "Michael";
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(null, user);
        TeacherDto expectedDto = mock(TeacherDto.class);
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.of(teacher));
        when(teacherMapper.mapWithUser(teacher))
            .thenReturn(expectedDto);

    TeacherDto result =
            service.updateFirstName(teacherId, newFirstName);

    assertEquals(newFirstName, teacher.getUser().getFirstName());
        assertSame(expectedDto, result);
        verify(teacherRepository).findByIdWithUser(teacherId);
        verify(teacherRepository).flush();
        verify(teacherMapper).mapWithUser(teacher);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringFirstNameUpdate() {
        Long teacherId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(null, user);
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.of(teacher));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(teacherRepository)
            .flush();

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateFirstName(teacherId, "Michael")
        );

    assertEquals(
            "Teacher name not updated due to a database exception",
            exception.getMessage()
        );
    verify(teacherMapper, never())
            .mapWithUser(any(TeacherEntity.class));
    }

    void shouldUpdateLastName_whenTeacherExists() {
        Long teacherId = 1L;
        String newLastName = "Brown";
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(null, user);
        TeacherDto expectedDto = mock(TeacherDto.class);
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.of(teacher));
        when(teacherMapper.mapWithUser(teacher))
            .thenReturn(expectedDto);

    TeacherDto result =
            service.updateLastName(teacherId, newLastName);

    assertEquals(newLastName, teacher.getUser().getLastName());
        assertSame(expectedDto, result);
        verify(teacherRepository).findByIdWithUser(teacherId);
        verify(teacherRepository).flush();
        verify(teacherMapper).mapWithUser(teacher);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringLastNameUpdate() {
        Long teacherId = 1L;
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(null, user);
        when(teacherRepository.findByIdWithUser(teacherId))
            .thenReturn(Optional.of(teacher));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(teacherRepository)
            .flush();

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateLastName(teacherId, "Brown")
        );

    assertEquals(
            "Database error due to updating teacher last name",
            exception.getMessage()
        );
    verify(teacherMapper, never())
            .mapWithUser(any(TeacherEntity.class));
    }

    void shouldUpdateCourse_whenNewCourseProvided() {
        Long teacherId = 1L;
        Long oldCourseId = 10L;
        Long newCourseId = 20L;
        CourseEntity oldCourse = mock(CourseEntity.class);
        CourseEntity newCourse = mock(CourseEntity.class);
        when(oldCourse.getId()).thenReturn(oldCourseId);
        when(newCourse.getId()).thenReturn(newCourseId);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(oldCourse, user);
        CourseDto courseDto = mock(CourseDto.class);
        TeacherDto expectedDto = mock(TeacherDto.class);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        when(courseRepository.findById(newCourseId))
            .thenReturn(Optional.of(newCourse));
        when(courseMapper.map(newCourse))
            .thenReturn(courseDto);
        when(teacherMapper.mapWithCourse(teacher, courseDto))
            .thenReturn(expectedDto);

    TeacherDto result =
            service.updateCourse(teacherId, newCourseId);

    assertSame(newCourse, teacher.getCourse());
        assertSame(expectedDto, result);
        verify(teacherRepository).findById(teacherId);
        verify(courseRepository).findById(newCourseId);
        verify(teacherRepository).flush();
        verify(courseMapper).map(newCourse);
        verify(teacherMapper).mapWithCourse(teacher, courseDto);
    }

    @Test
    void shouldThrowServiceException_whenTeacherAlreadyBelongsToCourse() {
        Long teacherId = 1L;
        Long courseId = 10L;
        CourseEntity course = mock(CourseEntity.class);
        when(course.getId()).thenReturn(courseId);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(course, user);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(teacherId, courseId)
        );

    assertEquals(
            "Teacher already belongs to course: " + courseId,
            exception.getMessage()
        );
    verify(teacherRepository, never()).flush();
        verifyNoInteractions(courseMapper, teacherMapper);
    }

    @Test
    void shouldThrowServiceException_whenCourseNotFoundDuringUpdate() {
        Long teacherId = 1L;
        Long courseId = 20L;
        CourseEntity oldCourse = mock(CourseEntity.class);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(oldCourse, user);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.empty());

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(teacherId, courseId)
        );

    assertEquals("Course not found", exception.getMessage());
    verify(teacherRepository, never()).flush();
        verifyNoInteractions(courseMapper, teacherMapper);
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCourseUpdate() {
        Long teacherId = 1L;
        Long newCourseId = 20L;
        CourseEntity oldCourse = mock(CourseEntity.class);
        CourseEntity newCourse = mock(CourseEntity.class);
        when(oldCourse.getId()).thenReturn(10L);
        UserEntity user =
            new UserEntity(
                "John",
                "Smith",
                "john.smith",
                "password"
            );
        TeacherEntity teacher =
            new TeacherEntity(oldCourse, user);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        when(courseRepository.findById(newCourseId))
            .thenReturn(Optional.of(newCourse));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(teacherRepository)
            .flush();

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(teacherId, newCourseId)
        );

    assertEquals(
            "Database error due to updating course",
            exception.getMessage()
        );
    verifyNoInteractions(courseMapper, teacherMapper);
    }

    void shouldDeleteTeacher_whenTeacherExists() {
        Long teacherId = 1L;
        TeacherEntity teacher = mock(TeacherEntity.class);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));

    service.delete(teacherId);

    verify(teacherRepository).findById(teacherId);
        verify(teacherRepository).delete(teacher);
        verify(teacherRepository).flush();
    }

    @Test
    void shouldThrowServiceException_whenTeacherNotFoundDuringDelete() {
        Long teacherId = 1L;
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.empty());

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(teacherId)
        );

    assertEquals("Teacher not found", exception.getMessage());
    verify(teacherRepository, never())
            .delete(any(TeacherEntity.class));
    verify(teacherRepository, never()).flush();
    }

    @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringDelete() {
        Long teacherId = 1L;
        TeacherEntity teacher = mock(TeacherEntity.class);
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(teacherRepository)
            .flush();

    ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(teacherId)
        );

    assertEquals(
            "Teacher not deleted due to a database exception",
            exception.getMessage()
        );
    verify(teacherRepository).delete(teacher);
        verify(teacherRepository).flush();
    }
}
