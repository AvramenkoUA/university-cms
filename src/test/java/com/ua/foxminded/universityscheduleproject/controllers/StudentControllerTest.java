package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.StudentController;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.model.dto.StudentDto;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(StudentController.class)
public class StudentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    StudentService service;

    @Test
    void menu_shouldReturn200OkAndView_whenRequest() throws Exception {

        mockMvc.perform(get("/students")).andExpect(status().isOk())
            .andExpect(view().name("students/studentMenu"));
    }

    @Test
    void allStudents_shouldReturn200OkViewAndStudents_whenRequested() throws Exception {

        GroupDto group = GroupDto.builder().id(1L).name("test group name").build();
        UserDto user = UserDto.builder().id(1L).build();

        StudentDto student1 = StudentDto.builder().id(1L).group(group).user(user).build();
        StudentDto student2 = StudentDto.builder().id(2L).group(group).user(user).build();
        List<StudentDto> students = List.of(student1, student2);

        when(service.allStudentsWithGroupsAndUsers()).thenReturn(students);

        mockMvc.perform(get("/students/all")).andExpect(status().isOk())
            .andExpect(view().name("students/allStudents"))
            .andExpect(model().attribute("students", students));
    }
}
