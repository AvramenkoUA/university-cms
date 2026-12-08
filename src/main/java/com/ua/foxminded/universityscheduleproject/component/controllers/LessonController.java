package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.LessonDto;
import com.ua.foxminded.universityscheduleproject.service.LessonService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/lessons")
@Controller
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    public String menu() {
        return "lessons/lessonMenu";
    }

    @GetMapping(path = "/all")
    public String allLessons(Model model) {
        List<LessonDto> allLessons = lessonService.allLessons();
        model.addAttribute("lessons", allLessons);
        return "lessons/allLessons";
    }
}
