package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.GroupController;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.service.GroupService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(GroupController.class)
public class GroupControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    GroupService service;

    @Test
    void menu_shouldReturn200okAndView_whenRequests() throws Exception {

        mockMvc.perform(get("/groups")).andExpect(status().isOk())
            .andExpect(view().name("groups/groupMenu"));
    }

    @Test
    void menu_shouldReturn200okViewAndGroups_whenRequests() throws Exception {
        FacultyDto faculty = FacultyDto.builder().id(1L).build();
        GroupDto group = GroupDto.builder().id(1L).name("Name Test").faculty(faculty).build();
        GroupDto group2 = GroupDto.builder().id(2L).name("Name Test").faculty(faculty).build();
        List<GroupDto> groups = List.of(group, group2);

        when(service.allGroups()).thenReturn(groups);

        mockMvc.perform(get("/groups/all"))
            .andExpect(status().isOk()).andExpect(view().name("groups/allGroups"))
            .andExpect(model().attribute("groups", groups));
    }
}
