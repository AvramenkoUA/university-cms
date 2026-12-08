package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.GroupDto;
import com.ua.foxminded.universityscheduleproject.service.GroupService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RequestMapping(path = "/groups")
@Controller
public class GroupController {
    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping
    public String menu() {
        return "groups/groupMenu";
    }

    @GetMapping(path = "/all")
    public String allGroups(Model model) {
        List<GroupDto> allGroups = groupService.allGroups();
        model.addAttribute("groups", allGroups);
        return "groups/allGroups";
    }
}
