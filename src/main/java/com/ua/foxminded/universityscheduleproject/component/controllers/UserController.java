package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.UserDto;
import com.ua.foxminded.universityscheduleproject.model.enums.Role;
import com.ua.foxminded.universityscheduleproject.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@RequestMapping(path = "/users")
@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    public String menu() {
        return "users/userMenu";
    }

    @GetMapping(path = "/all")
    public String allUsers(Model model) {
        List<UserDto> allUsers = userService.findAll();
        model.addAttribute("users", allUsers);

        return "users/allUsers";
    }

    @PostMapping("/change-role")
    public String changeRole(
        @RequestParam Long userId,
        @RequestParam Role role) {
            userService.changeRole(userId, role);

        return "redirect:/users/all";
    }
}
