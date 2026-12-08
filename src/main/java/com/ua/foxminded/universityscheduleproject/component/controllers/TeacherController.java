package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.TeacherDto;
import com.ua.foxminded.universityscheduleproject.service.TeacherService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/teachers")
@Controller
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String menu() {
        return "teachers/teacherMenu";
    }

    @GetMapping(path = "/all")
    public String allTeachers(Model model) {
        List<TeacherDto> allTeachers = teacherService.allTeachers();
        model.addAttribute("teachers", allTeachers);
        return "teachers/allTeachers";
    }
}
