package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.FacultyController;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.service.FacultyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(FacultyController.class)
public class FacultyControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FacultyService service;

    @Test
    void shouldReturn200OkAndView_whenRequests() throws Exception {

        mockMvc.perform(get("/faculties")).andExpect(status().isOk())
            .andExpect(view().name("faculties/facultyMenu"));
    }

    @Test
    void shouldReturn200OkViewAndFaculties_whenRequests() throws Exception {

        FacultyDto faculty = FacultyDto.builder().id(1L).name("test name").description("test description").build();
        FacultyDto faculty2 = FacultyDto.builder().id(2L).name("test name2").description("test description2").build();
        List<FacultyDto> faculties = List.of(faculty, faculty2);

        when(service.allFaculties()).thenReturn(faculties);

        mockMvc.perform(get("/faculties/all"))
            .andExpect(status().isOk()).andExpect(view().name("faculties/allFaculties"))
            .andExpect(model().attribute("faculties", faculties));
    }
}
