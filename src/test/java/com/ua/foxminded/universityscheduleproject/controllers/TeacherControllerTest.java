package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.TeacherController;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.service.TeacherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TeacherController.class)
public class TeacherControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TeacherService service;

    @Test
    void menu_shouldReturn200OkAndView_WhenRequested() throws Exception {

        mockMvc.perform(get("/teachers")).andExpect(status().isOk())
            .andExpect(view().name("teachers/teacherMenu"));
    }

    @Test
    void allCourses_shouldReturn200OkViewAndCourses_WhenRequested() throws Exception {

        UserDto user = UserDto.builder().id(1L).build();
        CourseDto course = CourseDto.builder().id(1L).build();
        TeacherDto teacher = TeacherDto.builder().id(1L).user(user).course(course).build();
        TeacherDto teacher2 = TeacherDto.builder().id(2L).user(user).course(course).build();

        List<TeacherDto> teachers = List.of(teacher, teacher2);
        when(service.allTeachers()).thenReturn(teachers);

        mockMvc.perform(get("/teachers/all")).andExpect(status()
                .isOk()).andExpect(view().name("teachers/allTeachers"))
            .andExpect(model().attribute("teachers", teachers));
    }
}
