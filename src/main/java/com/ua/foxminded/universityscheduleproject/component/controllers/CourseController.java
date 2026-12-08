package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.service.CourseService;
import com.ua.foxminded.universityscheduleproject.service.FacultyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping(path = "/courses")
public class CourseController {

    private final CourseService courseService;
    private final FacultyService facultyService;

    public CourseController(CourseService courseService, FacultyService facultyService
    ) {
        this.courseService = courseService;
        this.facultyService = facultyService;
    }

    @GetMapping
    public String menu() {
        return "courses/courseMenu";
    }

    @GetMapping(path = "/all")
    public String allCourses(Model model) {
        List<CourseDto> courses = courseService.allCourses();
        model.addAttribute("courses", courses);
        return "courses/allCourses";
    }

    @GetMapping(path = "/add-course-panel")
    public String addCoursePanel() {
        return "courses/addCoursePanel";
    }

    @PostMapping(path = "/add-course")
    public String addCourse(
        @RequestParam String name,
        @RequestParam String description
    ) {
        courseService.create(name, description);
        return "redirect:/courses/all";
    }

    @GetMapping(path = "/course-details")
    public String courseDetails(Model model,
                                @RequestParam Long courseId
    ) {
        CourseDto requestedCourse = courseService.findByIdWithFacultiesAndGroups(courseId);
        model.addAttribute("course", requestedCourse);
        return "courses/viewDetails";
    }

    @PostMapping(path = "/course-delete")
    public String delete(
        @RequestParam Long id
    ) {
        courseService.delete(id);
        return "redirect:/courses/all";
    }

    @GetMapping(path = "/edit-course")
    public String edit(Model model,
                       @RequestParam Long id
    ) {
        CourseDto requestedCourse = courseService.findById(id);
        model.addAttribute("course", requestedCourse);
        return "courses/editCourse";
    }

    @PostMapping(path = "/edit-course-name")
    public String editCourseName(
        @RequestParam Long id,
        @RequestParam String name
    ) {
        courseService.updateName(id, name);
        return "redirect:/courses/all";
    }

    @PostMapping(path = "/edit-course-description")
    public String editDescription(
        @RequestParam Long id,
        @RequestParam String description
    ) {
        courseService.updateDescription(id, description);
        return "redirect:/courses/all";
    }

    @PostMapping(path = "/delete-faculty-from-course")
    public String deleteFacultyFromCourse(
        @RequestParam Long facultyId,
        @RequestParam Long courseId,
        RedirectAttributes redirectAttributes
    ) {
        facultyService.deleteCourse(facultyId, courseId);
        redirectAttributes.addAttribute("courseId", courseId);

        return "redirect:/courses/course-details";
    }

    @GetMapping(path = "/add-faculty-to-course-panel")
    public String addFacultyPanel(Model model,
                                  @RequestParam Long courseId) {
        List<FacultyDto> facultiesNotOnRequestedCourse = facultyService.facultiesNotOnRequestedCourse(courseId);
        model.addAttribute("faculties", facultiesNotOnRequestedCourse);
        model.addAttribute("courseId", courseId);
        return "courses/addFaculties";
    }

    @PostMapping(path = "/add-faculty-to-course")
    public String addFacultyToCourse(@RequestParam Long facultyId,
                                     @RequestParam Long courseId,
                                     RedirectAttributes redirectAttributes) {
        facultyService.addCourse(facultyId, courseId);
        redirectAttributes.addAttribute("courseId", courseId);
        redirectAttributes.addFlashAttribute( "success", "Course added successfully");
        return "redirect:/courses/course-details";
    }
}
