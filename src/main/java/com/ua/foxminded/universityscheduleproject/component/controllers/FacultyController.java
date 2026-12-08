package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.service.FacultyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/faculties")
@Controller
public class FacultyController {
    private final FacultyService facultyService;

    public FacultyController(FacultyService facultyService) {
        this.facultyService = facultyService;
    }

    @GetMapping
    public String menu() {
        return "faculties/facultyMenu";
    }

    @GetMapping(path = "/all")
    public String allFaculties(Model model) {
        List<FacultyDto> allFaculties = facultyService.allFaculties();
        model.addAttribute("faculties", allFaculties);
        return "faculties/allFaculties";
    }
}
