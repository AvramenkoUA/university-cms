package com.ua.foxminded.universityscheduleproject.service;

import com.ua.foxminded.universityscheduleproject.exceptions.ServiceException;
import com.ua.foxminded.universityscheduleproject.util.ServiceValidator;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.CourseRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.LessonRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.RoomRepository;
import com.ua.foxminded.universityscheduleproject.infrastructure.dao.repository.TeacherRepository;
import com.ua.foxminded.universityscheduleproject.mapper.CourseMapper;
import com.ua.foxminded.universityscheduleproject.mapper.LessonMapper;
import com.ua.foxminded.universityscheduleproject.mapper.RoomMapper;
import com.ua.foxminded.universityscheduleproject.mapper.TeacherMapper;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.LessonDto;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.entity.CourseEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.LessonEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.RoomEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;
    private final LessonMapper lessonMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final RoomMapper roomMapper;
    private static final Logger log = LoggerFactory.getLogger(LessonService.class);

    public LessonService(LessonRepository lessonRepository, CourseRepository courseRepository,
                         TeacherRepository teacherRepository, RoomRepository roomRepository, LessonMapper lessonMapper,
                         CourseMapper courseMapper, TeacherMapper teacherMapper, RoomMapper roomMapper) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
        this.lessonMapper = lessonMapper;
        this.courseMapper = courseMapper;
        this.teacherMapper = teacherMapper;
        this.roomMapper = roomMapper;
    }

    @Transactional
    public LessonDto create(String time, Long courseId, Long teacherId, Long roomId) {
        ServiceValidator.requirePositiveId(courseId, "Id must be a positive");
        ServiceValidator.requirePositiveId(teacherId, "Id must be a positive");
        ServiceValidator.requirePositiveId(roomId, "Id must be a positive");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm");
        LocalDateTime formattedTime;
        try {
            formattedTime = LocalDateTime.parse(time, dateTimeFormatter);
        } catch (DateTimeParseException e) {
            log.warn("User entered time in wrong format", e);
            throw new ServiceException("Please enter date and time in format yyyy.MM.dd hh:mm", e);
        }
        CourseEntity requestedCourse = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        TeacherEntity requestedTeacher = teacherRepository.findById(teacherId).orElseThrow(()
            -> new ServiceException("Teacher not found"));
        RoomEntity requestedRoom = roomRepository.findById(roomId).orElseThrow(()
            -> new ServiceException("Room not found"));
        List<LessonEntity> lessonsOnRequestedTime = lessonRepository.findByTime(formattedTime);
        if (lessonsOnRequestedTime.stream().anyMatch(lesson -> lesson.getRoom().getId().equals(requestedRoom.getId()))) {
            throw new ServiceException("At this time and room already exists another lesson");
        }
        if (!requestedTeacher.getCourse().getId().equals(requestedCourse.getId())) {
            throw new ServiceException("This teacher belong to another course and can not teach this course");
        }
        if (lessonsOnRequestedTime.stream().anyMatch(
            lesson -> lesson.getTeacher().getId().equals(requestedTeacher.getId()))) {
            throw new ServiceException("This Teacher already has lesson at this time");
        }
        try {
            LessonEntity createdLesson = lessonRepository.saveAndFlush(
                new LessonEntity(formattedTime, requestedCourse, requestedTeacher, requestedRoom));
            log.info("New Lesson created successfully");
            return lessonMapper.map(createdLesson);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Lesson not created due to database error", e);
        }
    }

    @Transactional
    public List<LessonDto> allLessons() {
        try {
            return lessonRepository.allLessons().stream().map(lesson ->
                lessonMapper.mapWithAllFields(lesson, courseMapper.map(lesson.getCourse()),
                    teacherMapper.mapWithUser(lesson.getTeacher()),
                    roomMapper.map(lesson.getRoom()))).toList();
        } catch (DataAccessException e) {
            throw new ServiceException("Lessons not loaded due to database error", e);
        }
    }

    private LessonEntity findByIdInner(Long id) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        LessonEntity entity = lessonRepository.findById(id).orElseThrow(() -> new ServiceException("Lesson not found"));
        log.info("Lesson found successfully");
        return entity;
    }

    private LessonEntity findByIdInnerWithAllFields(Long id) {
        ServiceValidator.requirePositiveId(id, "Id must be a positive");
        LessonEntity entity = lessonRepository.findByIdWithAllFields(id).orElseThrow(() -> new ServiceException("Lesson not found"));
        log.info("Lesson found successfully");
        return entity;
    }

    @Transactional(readOnly = true)
    public LessonDto read(Long id) {
        LessonEntity entity = findByIdInnerWithAllFields(id);
        CourseDto courseDto = courseMapper.map(entity.getCourse());
        TeacherDto teacherDto = teacherMapper.mapWithUser(entity.getTeacher());
        RoomDto roomDto = roomMapper.map(entity.getRoom());
        return lessonMapper.mapWithAllFields(entity, courseDto, teacherDto, roomDto);
    }

    @Transactional
    public LessonDto updateCourse(Long lessonId, Long courseId) {
        ServiceValidator.requirePositiveId(lessonId, "Id must be a positive");
        ServiceValidator.requirePositiveId(courseId, "Id must be a positive");
        LessonEntity requestedLesson = findByIdInner(lessonId);
        CourseEntity requestedCourse = courseRepository.findById(courseId).orElseThrow(()
            -> new ServiceException("Course not found"));
        if (requestedLesson.getCourse().getId().equals(courseId)) {
            throw new ServiceException("This course already assigned to the lesson");
        }
        List<TeacherEntity> availableTeachers =
            teacherRepository.findAvailableTeacher(requestedCourse.getId(), requestedLesson.getTime());
        if (availableTeachers.isEmpty()) {
            throw new ServiceException("There is no free teacher for this lesson");
        }
        requestedLesson.setTeacher(availableTeachers.getFirst());
        requestedLesson.setCourse(requestedCourse);
        try {
            lessonRepository.flush();
            log.info("Course updated successfully");
            return lessonMapper.map(requestedLesson);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to course update", e);
        }
    }

    @Transactional
    public LessonDto updateTime(Long id, String newTime) {
        LessonEntity requestedLesson = findByIdInner(id);
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("yyyy.MM.dd HH.mm");
        LocalDateTime formattedTime;
        try {
            formattedTime = LocalDateTime.parse(newTime, timeFormat);
        } catch (DateTimeParseException e) {
            log.warn("Date time wrong format", e);
            throw new ServiceException("Please enter date and time in format yyyy.MM.dd HH.mm", e);
        }
        if (requestedLesson.getTime().equals(formattedTime)) {
            throw new ServiceException("This lesson already has the same time");
        }
        if (lessonRepository.existsByRoomAndTime(requestedLesson.getRoom().getId(), formattedTime)) {
            throw new ServiceException("At this time and room already exists another lesson " + formattedTime);
        }
        if (teacherRepository.existsTeachersLessonByTime(requestedLesson.getTeacher().getId(), formattedTime)) {
            throw new ServiceException("This Teacher already has lesson at this time " + formattedTime);
        }
        requestedLesson.setTime(formattedTime);
        try {
            lessonRepository.flush();
            log.info("Lessons time changed ");
            return lessonMapper.map(requestedLesson);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to time changing", e);
        }
    }

    @Transactional
    public LessonDto updateTeacher(Long lessonId, Long teacherId) {
        ServiceValidator.requirePositiveId(teacherId, "Id must be a positive");
        LessonEntity requestedLesson = findByIdInner(lessonId);
        TeacherEntity requestedTeacher = teacherRepository.findById(teacherId).orElseThrow(()
            -> new ServiceException("Teacher not found"));
        if (requestedLesson.getTeacher().getId().equals(requestedTeacher.getId())) {
            log.warn("Requested teacher already exists on requested lesson");
            throw new ServiceException("Requested teacher already exists on requested lesson");
        }
        if (!requestedLesson.getCourse().getId().equals(requestedTeacher.getCourse().getId())) {
            throw new ServiceException("Requested teacher and requested lesson has different courses");
        }
        LocalDateTime requestedLessonTime = requestedLesson.getTime();
        if (teacherRepository.existsTeachersLessonByTime(teacherId, requestedLessonTime)) {
            log.warn("Requested teacher already has lesson at this time");
            throw new ServiceException("Requested teacher already has lesson at this time");
        }
        requestedLesson.setTeacher(requestedTeacher);
        try {
            lessonRepository.flush();
            log.info("Teacher changed successfully");
            return lessonMapper.map(requestedLesson);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to change teacher", e);
        }
    }

    @Transactional
    public LessonDto updateRoom(Long lessonId, Long roomId) {
        ServiceValidator.requirePositiveId(roomId, "Id must be a positive");
        LessonEntity requestedLesson = findByIdInner(lessonId);
        LocalDateTime requestedLessonsTime = requestedLesson.getTime();
        RoomEntity requestedRoom = roomRepository.findById(roomId).orElseThrow(()
            -> new ServiceException("Requested room not found"));
        if (requestedLesson.getRoom().getId().equals(requestedRoom.getId())) {
            log.warn("Requested room already belong to requested lesson");
            throw new ServiceException("Requested room already belong to requested lesson");
        }
        if (lessonRepository.existsByRoomAndTime(roomId, requestedLessonsTime)) {
            throw new ServiceException(
                "There is already another lesson in requested time at the same time with requested lesson");
        }
        requestedLesson.setRoom(requestedRoom);
        try {
            lessonRepository.flush();
            log.debug("Room updated successfully");
            return lessonMapper.map(requestedLesson);
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to room update", e);
        }
    }

    @Transactional
    public void delete(Long id) {
        LessonEntity lessonEntity = findByIdInner(id);
        try {
            lessonRepository.delete(lessonEntity);
            lessonRepository.flush();
            log.debug("Lesson deleted successfully");
        } catch (DataIntegrityViolationException e) {
            throw new ServiceException("Database error due to lesson removing", e);
        }
    }
}
