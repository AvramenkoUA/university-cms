package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.StudentDto;
import com.ua.foxminded.universityscheduleproject.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/students")
@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String menu() {
        return "students/studentMenu";
    }

    @GetMapping(path = "/all")
    public String allStudents(Model model) {
        List<StudentDto> allStudents = studentService.allStudentsWithGroupsAndUsers();
        model.addAttribute("students", allStudents);
        return "students/allStudents";
    }
}
