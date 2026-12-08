package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.CourseController;
import com.ua.foxminded.universityscheduleproject.component.controllers.RoomController;
import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.RoomDto;
import com.ua.foxminded.universityscheduleproject.service.CourseService;
import com.ua.foxminded.universityscheduleproject.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoomController.class)
public class RoomControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RoomService service;

    @Test
    void menu_shouldReturn200OkAndView_WhenRequested() throws Exception {

        mockMvc.perform(get("/rooms")).andExpect(status().isOk())
            .andExpect(view().name("rooms/roomMenu"));
    }

    @Test
    void allCourses_shouldReturn200OkViewAndCourses_WhenRequested() throws Exception {

        BuildingDto build = BuildingDto.builder().id(1L).build();
        RoomDto room = RoomDto.builder().id(1L).number(10L).capacity(10L)
            .building(build).build();
        RoomDto room2 = RoomDto.builder().id(2L).number(10L).capacity(10L)
            .building(build).build();

        List<RoomDto> rooms = List.of(room, room2);
        when(service.allRooms()).thenReturn(rooms);

        mockMvc.perform(get("/rooms/all")).andExpect(status()
                .isOk()).andExpect(view().name("rooms/allRooms"))
            .andExpect(model().attribute("rooms", rooms));
    }
}
