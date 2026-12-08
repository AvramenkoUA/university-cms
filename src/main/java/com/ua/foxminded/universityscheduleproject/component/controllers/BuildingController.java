package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.BuildingDto;
import com.ua.foxminded.universityscheduleproject.service.BuildingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/buildings")
@Controller
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    @GetMapping
    public String menu() {
        return "buildings/buildingMenu";
    }

    @GetMapping(path = "/all")
    public String allBuildings(Model model) {
        List<BuildingDto> allBuildings = buildingService.allBuildings();
        model.addAttribute("buildings", allBuildings);
        return "buildings/allBuildings";
    }
}
