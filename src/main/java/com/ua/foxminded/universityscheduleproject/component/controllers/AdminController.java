package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.AdminDto;
import com.ua.foxminded.universityscheduleproject.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/admins")
@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public String menu() {
        return "admins/adminMenu";
    }

    @GetMapping(path = "/all")
    public String all(Model model) {
        List<AdminDto> allAdmins = adminService.allAdmins();
        model.addAttribute("admins", allAdmins);
        return "admins/allAdmins";
    }
}


