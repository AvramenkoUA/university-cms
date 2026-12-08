package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.AdminController;
import com.ua.foxminded.universityscheduleproject.model.dto.AdminDto;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.service.AdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(AdminController.class)
public class AdminControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AdminService service;

    @Test
    void menu_shouldReturn200OkAndView_whenRequested() throws Exception {
        mockMvc.perform(get("/admins")).andExpect(status()
            .isOk()).andExpect(view().name("admins/adminMenu"));
    }

    @Test
    void shouldReturn200OkViewAndAdmins_whenRequested() throws Exception {
        UserDto user = UserDto.builder().id(1L).build();
        AdminDto admin1 = AdminDto.builder().id(1L).user(user).build();
        AdminDto admin2 = AdminDto.builder().id(2L).user(user).build();
        List<AdminDto> admins = List.of(admin1, admin2);
        when(service.allAdmins()).thenReturn(admins);
        mockMvc.perform(get("/admins/all")).andExpect(status().isOk())
            .andExpect(view().name("admins/allAdmins")).andExpect(model().attribute("admins", admins));
    }
}
