package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.BuildingController;
import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.service.BuildingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(BuildingController.class)
public class BuildingControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    BuildingService service;

    @Test
    void name_shouldReturn200OkAndView_whenRequest() throws Exception {

        mockMvc.perform(get("/buildings")).andExpect(status().isOk())
            .andExpect(view().name("buildings/buildingMenu"));
    }

    @Test
    void shouldReturn200OkViewAndBuildings_whenRequested() throws Exception {
        BuildingDto building1 = BuildingDto.builder().id(1L).name("Test name").address("test address").build();
        BuildingDto building2 = BuildingDto.builder().id(2L).name("Test name2").address("test address2").build();
        List<BuildingDto> buildings = List.of(building1, building2);

        when(service.allBuildings()).thenReturn(buildings);

        mockMvc.perform(get("/buildings/all")).andExpect(status().isOk())
            .andExpect(view().name("buildings/allBuildings")).andExpect(model().attribute("buildings", buildings));
    }
}
