package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.LessonRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.RoomRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.TeacherRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.mapper.LessonMapper;
import com.ua.foxminded.universityscheduleproject.mapper.RoomMapper;
import com.ua.foxminded.universityscheduleproject.mapper.TeacherMapper;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.LessonDto;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {
    @Mock
    private LessonRepository lessonRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private LessonMapper lessonMapper;
    @Mock
    private CourseMapper courseMapper;
    @Mock
    private TeacherMapper teacherMapper;
    @Mock
    private RoomMapper roomMapper;
    @InjectMocks
    private LessonService service;

    @Test
    void shouldCreateLesson_whenValidDataProvided() {
        String time = "2026.09.10 10:30";
        LocalDateTime formattedTime =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        Long courseId = 1L;
        Long teacherId = 2L;
        Long roomId = 3L;
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        when(course.getId()).thenReturn(courseId);
        when(teacher.getCourse()).thenReturn(course);
        LessonEntity savedLesson = mock(LessonEntity.class);
        LessonDto expectedDto = mock(LessonDto.class);
        when(courseRepository.findById(courseId))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(roomId))
            .thenReturn(Optional.of(room));
        when(lessonRepository.findByTime(formattedTime))
            .thenReturn(List.of());
        when(lessonRepository.saveAndFlush(any(LessonEntity.class)))
            .thenReturn(savedLesson);
        when(lessonMapper.map(savedLesson))
            .thenReturn(expectedDto);

      LessonDto result =
            service.create(time, courseId, teacherId, roomId);

        assertSame(expectedDto, result);
        verify(courseRepository).findById(courseId);
        verify(teacherRepository).findById(teacherId);
        verify(roomRepository).findById(roomId);
        verify(lessonRepository).findByTime(formattedTime);
        verify(lessonRepository).saveAndFlush(any(LessonEntity.class));
        verify(lessonMapper).map(savedLesson);
    }

  @Test
    void shouldThrowServiceException_whenCreateTimeFormatIsInvalid() {
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "wrong-time",
                1L,
                2L,
                3L
            )
        );
        assertEquals(
            "Please enter date and time in format yyyy.MM.dd hh:mm",
            exception.getMessage()
        );
        verifyNoInteractions(
            courseRepository,
            teacherRepository,
            roomRepository,
            lessonRepository
        );
    }

  @Test
    void shouldThrowServiceException_whenCourseNotFoundDuringCreate() {
        when(courseRepository.findById(1L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals("Course not found", exception.getMessage());
        verifyNoInteractions(
            teacherRepository,
            roomRepository,
            lessonRepository
        );
    }

  @Test
    void shouldThrowServiceException_whenTeacherNotFoundDuringCreate() {
        CourseEntity course = mock(CourseEntity.class);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals("Teacher not found", exception.getMessage());
        verifyNoInteractions(
            roomRepository,
            lessonRepository
        );
    }

  @Test
    void shouldThrowServiceException_whenRoomNotFoundDuringCreate() {
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(3L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals("Room not found", exception.getMessage());
        verifyNoInteractions(lessonRepository);
    }

  @Test
    void shouldThrowServiceException_whenRoomIsOccupiedDuringCreate() {
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        LessonEntity existingLesson = mock(LessonEntity.class);
        RoomEntity occupiedRoom = mock(RoomEntity.class);
        when(room.getId()).thenReturn(3L);
        when(occupiedRoom.getId()).thenReturn(3L);
        when(existingLesson.getRoom()).thenReturn(occupiedRoom);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(3L))
            .thenReturn(Optional.of(room));
        when(lessonRepository.findByTime(time))
            .thenReturn(List.of(existingLesson));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals(
            "At this time and room already exists another lesson",
            exception.getMessage()
        );
        verify(lessonRepository, never())
            .saveAndFlush(any(LessonEntity.class));
    }

  @Test
    void shouldThrowServiceException_whenTeacherBelongsToAnotherCourseDuringCreate() {
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        CourseEntity requestedCourse = mock(CourseEntity.class);
        CourseEntity teacherCourse = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        when(requestedCourse.getId()).thenReturn(1L);
        when(teacherCourse.getId()).thenReturn(99L);
        when(teacher.getCourse()).thenReturn(teacherCourse);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(requestedCourse));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(3L))
            .thenReturn(Optional.of(room));
        when(lessonRepository.findByTime(time))
            .thenReturn(List.of());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals(
            "This teacher belong to another course and can not teach this course",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenTeacherAlreadyHasLessonDuringCreate() {
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        LessonEntity existingLesson = mock(LessonEntity.class);
        TeacherEntity occupiedTeacher = mock(TeacherEntity.class);
        RoomEntity differentRoom = mock(RoomEntity.class);
        when(course.getId()).thenReturn(1L);
        when(teacher.getId()).thenReturn(2L);
        when(teacher.getCourse()).thenReturn(course);
        when(room.getId()).thenReturn(3L);
        when(differentRoom.getId()).thenReturn(99L);
        when(existingLesson.getRoom()).thenReturn(differentRoom);
        when(occupiedTeacher.getId()).thenReturn(2L);
        when(existingLesson.getTeacher()).thenReturn(occupiedTeacher);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(3L))
            .thenReturn(Optional.of(room));
        when(lessonRepository.findByTime(time))
            .thenReturn(List.of(existingLesson));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals(
            "This Teacher already has lesson at this time",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCreate() {
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        when(course.getId()).thenReturn(1L);
        when(teacher.getCourse()).thenReturn(course);
        when(courseRepository.findById(1L))
            .thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        when(roomRepository.findById(3L))
            .thenReturn(Optional.of(room));
        when(lessonRepository.findByTime(time))
            .thenReturn(List.of());
        when(lessonRepository.saveAndFlush(any(LessonEntity.class)))
            .thenThrow(new DataIntegrityViolationException("DB error"));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.create(
                "2026.09.10 10:30",
                1L,
                2L,
                3L
            )
        );
        assertEquals(
            "Lesson not created due to database error",
            exception.getMessage()
        );
        verifyNoInteractions(lessonMapper);
    }

    void shouldReturnLesson_whenLessonExists() {
        Long lessonId = 1L;
        LessonEntity lesson = mock(LessonEntity.class);
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        CourseDto courseDto = mock(CourseDto.class);
        TeacherDto teacherDto = mock(TeacherDto.class);
        RoomDto roomDto = mock(RoomDto.class);
        LessonDto expectedDto = mock(LessonDto.class);
        when(lesson.getCourse()).thenReturn(course);
        when(lesson.getTeacher()).thenReturn(teacher);
        when(lesson.getRoom()).thenReturn(room);
        when(lessonRepository.findByIdWithAllFields(lessonId))
            .thenReturn(Optional.of(lesson));
        when(courseMapper.map(course))
            .thenReturn(courseDto);
        when(teacherMapper.mapWithUser(teacher))
            .thenReturn(teacherDto);
        when(roomMapper.map(room))
            .thenReturn(roomDto);
        when(lessonMapper.mapWithAllFields(
            lesson,
            courseDto,
            teacherDto,
            roomDto
        )).thenReturn(expectedDto);

      LessonDto result = service.read(lessonId);

      assertSame(expectedDto, result);
      verify(courseMapper).map(course);
        verify(teacherMapper).mapWithUser(teacher);
        verify(roomMapper).map(room);
        verify(lessonMapper).mapWithAllFields(
            lesson,
            courseDto,
            teacherDto,
            roomDto
        );
    }

  @Test
    void shouldThrowServiceException_whenLessonNotFoundDuringRead() {
        when(lessonRepository.findByIdWithAllFields(1L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.read(1L)
        );
        assertEquals("Lesson not found", exception.getMessage());
        verifyNoInteractions(
            courseMapper,
            teacherMapper,
            roomMapper,
            lessonMapper
        );
    }

    void shouldUpdateCourse_whenValidCourseProvided() {
        Long lessonId = 1L;
        Long newCourseId = 2L;
        LessonEntity lesson = mock(LessonEntity.class);
        CourseEntity oldCourse = mock(CourseEntity.class);
        CourseEntity newCourse = mock(CourseEntity.class);
        TeacherEntity availableTeacher = mock(TeacherEntity.class);
        LessonDto expectedDto = mock(LessonDto.class);
        when(oldCourse.getId()).thenReturn(1L);
        when(newCourse.getId()).thenReturn(newCourseId);
        when(lesson.getCourse()).thenReturn(oldCourse);
        when(lessonRepository.findById(lessonId))
            .thenReturn(Optional.of(lesson));
        when(courseRepository.findById(newCourseId))
            .thenReturn(Optional.of(newCourse));
        when(teacherRepository.findAvailableTeacher(
            eq(newCourseId),
            any()
        )).thenReturn(List.of(availableTeacher));
        when(lessonMapper.map(lesson))
            .thenReturn(expectedDto);

      LessonDto result =
            service.updateCourse(lessonId, newCourseId);

      assertSame(expectedDto, result);
      verify(lesson).setTeacher(availableTeacher);
        verify(lesson).setCourse(newCourse);
        verify(lessonRepository).flush();
        verify(lessonMapper).map(lesson);
    }

  @Test
    void shouldThrowServiceException_whenSameCourseProvided() {
        CourseEntity course = mock(CourseEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        when(course.getId()).thenReturn(2L);
        when(lesson.getCourse()).thenReturn(course);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(courseRepository.findById(2L))
            .thenReturn(Optional.of(course));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(1L, 2L)
        );
        assertEquals(
            "This course already assigned to the lesson",
            exception.getMessage()
        );
        verify(lessonRepository, never()).flush();
    }

  @Test
    void shouldThrowServiceException_whenCourseNotFoundDuringUpdateCourse() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(courseRepository.findById(2L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(1L, 2L)
        );
        assertEquals("Course not found", exception.getMessage());
    }

  @Test
    void shouldThrowServiceException_whenNoTeacherAvailableForNewCourse() {
        CourseEntity oldCourse = mock(CourseEntity.class);
        CourseEntity newCourse = mock(CourseEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        when(oldCourse.getId()).thenReturn(1L);
        when(newCourse.getId()).thenReturn(2L);
        when(lesson.getCourse()).thenReturn(oldCourse);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(courseRepository.findById(2L))
            .thenReturn(Optional.of(newCourse));
        when(teacherRepository.findAvailableTeacher(
            eq(2L),
            any()
        )).thenReturn(List.of());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(1L, 2L)
        );
        assertEquals(
            "There is no free teacher for this lesson",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringCourseUpdate() {
        CourseEntity oldCourse = mock(CourseEntity.class);
        CourseEntity newCourse = mock(CourseEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        when(oldCourse.getId()).thenReturn(1L);
        when(newCourse.getId()).thenReturn(2L);
        when(lesson.getCourse()).thenReturn(oldCourse);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(courseRepository.findById(2L))
            .thenReturn(Optional.of(newCourse));
        when(teacherRepository.findAvailableTeacher(
            eq(2L),
            any()
        )).thenReturn(List.of(teacher));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(lessonRepository)
            .flush();
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateCourse(1L, 2L)
        );
        assertEquals(
            "Database error due to course update",
            exception.getMessage()
        );
        verifyNoInteractions(lessonMapper);
    }

    void shouldUpdateTime_whenValidTimeProvided() {
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        LocalDateTime oldTime =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        LocalDateTime newTime =
            LocalDateTime.of(2026, 9, 10, 12, 30);
        when(lesson.getTime()).thenReturn(oldTime);
        when(lesson.getRoom()).thenReturn(room);
        when(lesson.getTeacher()).thenReturn(teacher);
        when(room.getId()).thenReturn(3L);
        when(teacher.getId()).thenReturn(2L);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(lessonRepository.existsByRoomAndTime(3L, newTime))
            .thenReturn(false);
        when(teacherRepository.existsTeachersLessonByTime(2L, newTime))
            .thenReturn(false);
        LessonDto expectedDto = mock(LessonDto.class);
        when(lessonMapper.map(lesson))
            .thenReturn(expectedDto);

      LessonDto result =
            service.updateTime(1L, "2026.09.10 12.30");

      assertSame(expectedDto, result);
      verify(lesson).setTime(newTime);
        verify(lessonRepository).flush();
        verify(lessonMapper).map(lesson);
    }

  @Test
    void shouldThrowServiceException_whenUpdateTimeFormatIsInvalid() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTime(1L, "wrong-time")
        );
        assertEquals(
            "Please enter date and time in format yyyy.MM.dd HH.mm",
            exception.getMessage()
        );
        verify(lessonRepository, never()).flush();
    }

  @Test
    void shouldThrowServiceException_whenSameTimeProvided() {
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        LessonEntity lesson = mock(LessonEntity.class);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTime(
                1L,
                "2026.09.10 10.30"
            )
        );
        assertEquals(
            "This lesson already has the same time",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenRoomOccupiedDuringTimeUpdate() {
        LocalDateTime oldTime =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        LocalDateTime newTime =
            LocalDateTime.of(2026, 9, 10, 12, 30);
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        when(lesson.getTime()).thenReturn(oldTime);
        when(lesson.getRoom()).thenReturn(room);
        when(room.getId()).thenReturn(3L);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(lessonRepository.existsByRoomAndTime(3L, newTime))
            .thenReturn(true);
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTime(
                1L,
                "2026.09.10 12.30"
            )
        );
        assertEquals(
            "At this time and room already exists another lesson " + newTime,
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenTeacherBusyDuringTimeUpdate() {
        LocalDateTime oldTime =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        LocalDateTime newTime =
            LocalDateTime.of(2026, 9, 10, 12, 30);
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        when(lesson.getTime()).thenReturn(oldTime);
        when(lesson.getRoom()).thenReturn(room);
        when(lesson.getTeacher()).thenReturn(teacher);
        when(room.getId()).thenReturn(3L);
        when(teacher.getId()).thenReturn(2L);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(lessonRepository.existsByRoomAndTime(3L, newTime))
            .thenReturn(false);
        when(teacherRepository.existsTeachersLessonByTime(2L, newTime))
            .thenReturn(true);
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTime(
                1L,
                "2026.09.10 12.30"
            )
        );
        assertEquals(
            "This Teacher already has lesson at this time " + newTime,
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringTimeUpdate() {
        LocalDateTime oldTime =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        LocalDateTime newTime =
            LocalDateTime.of(2026, 9, 10, 12, 30);
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        TeacherEntity teacher = mock(TeacherEntity.class);
        when(lesson.getTime()).thenReturn(oldTime);
        when(lesson.getRoom()).thenReturn(room);
        when(lesson.getTeacher()).thenReturn(teacher);
        when(room.getId()).thenReturn(3L);
        when(teacher.getId()).thenReturn(2L);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(lessonRepository.existsByRoomAndTime(3L, newTime))
            .thenReturn(false);
        when(teacherRepository.existsTeachersLessonByTime(2L, newTime))
            .thenReturn(false);
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(lessonRepository)
            .flush();
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTime(
                1L,
                "2026.09.10 12.30"
            )
        );
        assertEquals(
            "Database error due to time changing",
            exception.getMessage()
        );
        verifyNoInteractions(lessonMapper);
    }

    void shouldUpdateTeacher_whenValidTeacherProvided() {
        Long lessonId = 1L;
        Long teacherId = 2L;
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity oldTeacher = mock(TeacherEntity.class);
        TeacherEntity newTeacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldTeacher.getId()).thenReturn(10L);
        when(newTeacher.getId()).thenReturn(teacherId);
        when(newTeacher.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(5L);
        when(lesson.getTeacher()).thenReturn(oldTeacher);
        when(lesson.getCourse()).thenReturn(course);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(lessonId))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(teacherId))
            .thenReturn(Optional.of(newTeacher));
        when(teacherRepository.existsTeachersLessonByTime(teacherId, time))
            .thenReturn(false);
        LessonDto expectedDto = mock(LessonDto.class);
        when(lessonMapper.map(lesson))
            .thenReturn(expectedDto);

      LessonDto result =
            service.updateTeacher(lessonId, teacherId);

      assertSame(expectedDto, result);
      verify(lesson).setTeacher(newTeacher);
        verify(lessonRepository).flush();
        verify(lessonMapper).map(lesson);
    }

  @Test
    void shouldThrowServiceException_whenTeacherNotFoundDuringUpdateTeacher() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTeacher(1L, 2L)
        );
        assertEquals("Teacher not found", exception.getMessage());
    }

  @Test
    void shouldThrowServiceException_whenSameTeacherProvided() {
        TeacherEntity teacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        when(teacher.getId()).thenReturn(2L);
        when(lesson.getTeacher()).thenReturn(teacher);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(teacher));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTeacher(1L, 2L)
        );
        assertEquals(
            "Requested teacher already exists on requested lesson",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenTeacherHasDifferentCourse() {
        CourseEntity lessonCourse = mock(CourseEntity.class);
        CourseEntity teacherCourse = mock(CourseEntity.class);
        TeacherEntity oldTeacher = mock(TeacherEntity.class);
        TeacherEntity requestedTeacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        when(oldTeacher.getId()).thenReturn(10L);
        when(requestedTeacher.getId()).thenReturn(2L);
        when(lessonCourse.getId()).thenReturn(1L);
        when(teacherCourse.getId()).thenReturn(99L);
        when(lesson.getTeacher()).thenReturn(oldTeacher);
        when(lesson.getCourse()).thenReturn(lessonCourse);
        when(requestedTeacher.getCourse())
            .thenReturn(teacherCourse);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(requestedTeacher));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTeacher(1L, 2L)
        );
        assertEquals(
            "Requested teacher and requested lesson has different courses",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenRequestedTeacherIsBusy() {
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity oldTeacher = mock(TeacherEntity.class);
        TeacherEntity requestedTeacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldTeacher.getId()).thenReturn(10L);
        when(requestedTeacher.getId()).thenReturn(2L);
        when(requestedTeacher.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(5L);
        when(lesson.getTeacher()).thenReturn(oldTeacher);
        when(lesson.getCourse()).thenReturn(course);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(requestedTeacher));
        when(teacherRepository.existsTeachersLessonByTime(2L, time))
            .thenReturn(true);
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTeacher(1L, 2L)
        );
        assertEquals(
            "Requested teacher already has lesson at this time",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringTeacherUpdate() {
        CourseEntity course = mock(CourseEntity.class);
        TeacherEntity oldTeacher = mock(TeacherEntity.class);
        TeacherEntity newTeacher = mock(TeacherEntity.class);
        LessonEntity lesson = mock(LessonEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldTeacher.getId()).thenReturn(10L);
        when(newTeacher.getId()).thenReturn(2L);
        when(newTeacher.getCourse()).thenReturn(course);
        when(course.getId()).thenReturn(5L);
        when(lesson.getTeacher()).thenReturn(oldTeacher);
        when(lesson.getCourse()).thenReturn(course);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(teacherRepository.findById(2L))
            .thenReturn(Optional.of(newTeacher));
        when(teacherRepository.existsTeachersLessonByTime(2L, time))
            .thenReturn(false);
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(lessonRepository)
            .flush();
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateTeacher(1L, 2L)
        );
        assertEquals(
            "Database error due to change teacher",
            exception.getMessage()
        );
        verifyNoInteractions(lessonMapper);
    }

    void shouldUpdateRoom_whenValidRoomProvided() {
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity oldRoom = mock(RoomEntity.class);
        RoomEntity newRoom = mock(RoomEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldRoom.getId()).thenReturn(1L);
        when(newRoom.getId()).thenReturn(2L);
        when(lesson.getRoom()).thenReturn(oldRoom);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(roomRepository.findById(2L))
            .thenReturn(Optional.of(newRoom));
        when(lessonRepository.existsByRoomAndTime(2L, time))
            .thenReturn(false);
        LessonDto expectedDto = mock(LessonDto.class);
        when(lessonMapper.map(lesson))
            .thenReturn(expectedDto);

      LessonDto result =
            service.updateRoom(1L, 2L);

      assertSame(expectedDto, result);
      verify(lesson).setRoom(newRoom);
        verify(lessonRepository).flush();
        verify(lessonMapper).map(lesson);
    }

  @Test
    void shouldThrowServiceException_whenRoomNotFoundDuringUpdateRoom() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(roomRepository.findById(2L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateRoom(1L, 2L)
        );
        assertEquals(
            "Requested room not found",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenSameRoomProvided() {
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity room = mock(RoomEntity.class);
        when(room.getId()).thenReturn(2L);
        when(lesson.getRoom()).thenReturn(room);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(roomRepository.findById(2L))
            .thenReturn(Optional.of(room));
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateRoom(1L, 2L)
        );
        assertEquals(
            "Requested room already belong to requested lesson",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenRoomOccupiedDuringUpdateRoom() {
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity oldRoom = mock(RoomEntity.class);
        RoomEntity newRoom = mock(RoomEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldRoom.getId()).thenReturn(1L);
        when(newRoom.getId()).thenReturn(2L);
        when(lesson.getRoom()).thenReturn(oldRoom);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(roomRepository.findById(2L))
            .thenReturn(Optional.of(newRoom));
        when(lessonRepository.existsByRoomAndTime(2L, time))
            .thenReturn(true);
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateRoom(1L, 2L)
        );
        assertEquals(
            "There is already another lesson in requested time at the same time with requested lesson",
            exception.getMessage()
        );
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringRoomUpdate() {
        LessonEntity lesson = mock(LessonEntity.class);
        RoomEntity oldRoom = mock(RoomEntity.class);
        RoomEntity newRoom = mock(RoomEntity.class);
        LocalDateTime time =
            LocalDateTime.of(2026, 9, 10, 10, 30);
        when(oldRoom.getId()).thenReturn(1L);
        when(newRoom.getId()).thenReturn(2L);
        when(lesson.getRoom()).thenReturn(oldRoom);
        when(lesson.getTime()).thenReturn(time);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        when(roomRepository.findById(2L))
            .thenReturn(Optional.of(newRoom));
        when(lessonRepository.existsByRoomAndTime(2L, time))
            .thenReturn(false);
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(lessonRepository)
            .flush();
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.updateRoom(1L, 2L)
        );
        assertEquals(
            "Database error due to room update",
            exception.getMessage()
        );
        verifyNoInteractions(lessonMapper);
    }

    void shouldDeleteLesson_whenLessonExists() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));

      service.delete(1L);

      verify(lessonRepository).findById(1L);
        verify(lessonRepository).delete(lesson);
        verify(lessonRepository).flush();
    }

  @Test
    void shouldThrowServiceException_whenLessonNotFoundDuringDelete() {
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.empty());
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(1L)
        );
        assertEquals("Lesson not found", exception.getMessage());
        verify(lessonRepository, never())
            .delete(any(LessonEntity.class));
        verify(lessonRepository, never()).flush();
    }

  @Test
    void shouldThrowServiceException_whenDatabaseErrorOccursDuringDelete() {
        LessonEntity lesson = mock(LessonEntity.class);
        when(lessonRepository.findById(1L))
            .thenReturn(Optional.of(lesson));
        doThrow(new DataIntegrityViolationException("DB error"))
            .when(lessonRepository)
            .flush();
        ServiceException exception = assertThrows(
            ServiceException.class,
            () -> service.delete(1L)
        );
        assertEquals(
            "Database error due to lesson removing",
            exception.getMessage()
        );
        verify(lessonRepository).delete(lesson);
        verify(lessonRepository).flush();
    }
}
