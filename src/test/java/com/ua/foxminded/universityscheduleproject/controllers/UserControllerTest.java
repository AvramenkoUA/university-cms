package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.UserController;
import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import com.ua.foxminded.universityscheduleproject.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
public class UserControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserService userService;

    @Test
    void menu_shouldReturnStatus200OkAndView_WhenRequested() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isOk())
            .andExpect(view().name("users/userMenu"));
    }

    @Test
    void allUsers_shouldReturnStatus200okViewAndModelWithUsers() throws Exception {
        UserDto user1 = UserDto.builder().id(1L).role(Role.ADMIN).build();
        UserDto user2 = UserDto.builder().id(2L).role(Role.STUDENT).build();
        UserDto user3 = UserDto.builder().id(3L).role(Role.TEACHER).build();
        List<UserDto> users = List.of(user1, user2, user3);
        when(userService.findAll()).thenReturn(users);
        mvc.perform(get("/users/all")).andExpect(status().isOk())
            .andExpect(view().name("users/allUsers"))
            .andExpect(model().attribute("users", users));
    }

    @Test
    void changeRole_shouldReturnStatusOkViewAndRedirect() throws Exception {
        Long userId = 1L;
        Role role = Role.TEACHER;
        Role newRole = Role.STUDENT;
        UserDto user1 = UserDto.builder().id(userId).role(role).build();
        when(userService.changeRole(userId, newRole)).thenReturn(user1);
        mvc.perform(post("/users/change-role").with(csrf()).with(user("admin").roles("ADMIN"))
                .param("userId", "1")
                .param("role", "STUDENT"))
            .andExpect(status().is(302))
            .andExpect(redirectedUrl("/users/all"));
        verify(userService).changeRole(userId, newRole);
    }
}
