package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.LessonController;
import com.ua.foxminded.universityscheduleproject.model.dto.*;
import com.ua.foxminded.universityscheduleproject.service.LessonService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(LessonController.class)
public class LessonControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LessonService service;

    @Test
    void shouldReturn200OkAndView_whenRequests() throws Exception {

        mockMvc.perform(get("/lessons"))
            .andExpect(status().isOk()).andExpect(view().name("lessons/lessonMenu"));
    }

    @Test
    void shouldReturn200OkViewAndLessons_whenRequests() throws Exception {
        CourseDto course = CourseDto.builder().id(1L).build();
        TeacherDto teacher = TeacherDto.builder().id(1L).build();
        RoomDto room = RoomDto.builder().id(1L).build();
        LessonDto lesson = LessonDto.builder().id(1L)
            .time(LocalDateTime.of(2026, 9, 17, 10, 30)).course(course)
            .teacher(teacher).room(room).build();
        LessonDto lesson2 = LessonDto.builder().id(2L)
            .time(LocalDateTime.of(2026, 9, 17, 10, 30)).course(course)
            .teacher(teacher).room(room).build();
        List<LessonDto> lessons = List.of(lesson, lesson2);
        when(service.allLessons()).thenReturn(lessons);

        mockMvc.perform(get("/lessons/all"))
            .andExpect(status().isOk()).andExpect(view().name("lessons/allLessons"))
            .andExpect(model().attribute("lessons", lessons));
    }
}
