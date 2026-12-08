package com.ua.foxminded.universityscheduleproject.controllers;

import com.ua.foxminded.universityscheduleproject.component.controllers.CourseController;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.model.dto.FacultyDto;
import com.ua.foxminded.universityscheduleproject.service.CourseService;
import com.ua.foxminded.universityscheduleproject.service.FacultyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.ExchangeResult;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CourseController.class)
public class CourseControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CourseService service;

    @MockitoBean
    FacultyService facultyService;

    @Test
    void menu_shouldReturn200OkAndView_WhenRequested() throws Exception {

        mockMvc.perform(get("/courses")).andExpect(status().isOk())
            .andExpect(view().name("courses/courseMenu"));
    }

    @Test
    void allCourses_shouldReturn200OkViewAndCourses_WhenRequested() throws Exception {

        CourseDto testCourse = CourseDto.builder().id(1L).name("Test name1").description("test Description1").build();
        CourseDto testCourse2 = CourseDto.builder().id(2L).name("Test name2").description("test Description2").build();
        CourseDto testCourse3 = CourseDto.builder().id(3L).name("Test name3").description("test Description3").build();

        List<CourseDto> courses = List.of(testCourse, testCourse2, testCourse3);
        when(service.allCourses()).thenReturn(courses);

        mockMvc.perform(get("/courses/all")).andExpect(status()
                .isOk()).andExpect(view().name("courses/allCourses"))
            .andExpect(model().attribute("courses", courses));
    }

    @Test
    void addCourse_shouldReturnStatus200OkView_whenRequested() throws Exception {
        mockMvc.perform(get("/courses/add-course-panel")).andExpect(status().isOk()).andExpect(view()
            .name("courses/addCoursePanel"));
    }


    @Test
    void addCourse_shouldReturnStatus302AndRedirect_whenRequested() throws Exception {

        String name = "test name";
        String description = "test description";
        CourseDto dto = CourseDto.builder().name(name).description(description).build();
        when(service.create(name, description)).thenReturn(dto);

        mockMvc.perform(post("/courses/add-course").with(csrf()).with(user("admin").roles("ADMIN"))
                .param("name", name).param("description", description)).andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));

        verify(service).create(name, description);
    }

    @Test
    void courseDetails_shouldReturnStatus200OkAndViewAndModel_whenRequested() throws Exception {

        Long courseId = 1L;
        String name = "test name";
        String description = "test description";
        CourseDto dto = CourseDto.builder().name(name).description(description).build();
        when(service.findByIdWithFacultiesAndGroups(courseId)).thenReturn(dto);

        mockMvc.perform(get("/courses/course-details").param("courseId", courseId.toString())).andExpect(
                status().isOk()).andExpect(model().attribute("course", dto))
            .andExpect(view().name("courses/viewDetails"));
    }

    @Test
    void deleteCourse_shouldReturnStatus302AndRedirect_whenRequested() throws Exception {
        Long id = 1L;
        mockMvc.perform(post("/courses/course-delete").param("id", id.toString())).andExpect(
            status().is(302)).andExpect(redirectedUrl("/courses/all"));
        verify(service).delete(id);
    }

    @Test
    void editCourse_shouldReturnStatus200OkAndView_whenRequested() throws Exception {
        Long id = 1L;
        String name = "test name";
        String description = "test description";
        CourseDto dto = CourseDto.builder().name(name).description(description).build();
        when(service.findById(id)).thenReturn(dto);
        mockMvc.perform(get("/courses/edit-course").param("id", id.toString())).andExpect(
            status().isOk()).andExpect(model().attribute("course", dto)).andExpect(
            view().name("courses/editCourse"));

        verify(service).findById(id);
    }

    @Test
    void editCourseName_shouldReturnStatus302AndEditCourseName_whenRequest() throws Exception {
        Long id = 1L;
        String name = "test name";
        String newName = "new test name";
        String description = "test description";
        CourseDto dto = CourseDto.builder().id(id).name(name).description(description).build();
        when(service.updateName(id, newName)).thenReturn(dto);

        mockMvc.perform(post("/courses/edit-course-name").param("id", id.toString())
                .param("name", newName)).andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));

        verify(service).updateName(id, newName);
    }

    @Test
    void editCourseDescription_shouldReturnStatus302AndEditCourseDescription_whenRequest() throws Exception {
        Long id = 1L;
        String name = "test name";
        String description = "test description";
        String newDescription = "new test description";
        CourseDto dto = CourseDto.builder().id(id).name(name).description(description).build();
        when(service.updateDescription(id, newDescription)).thenReturn(dto);

        mockMvc.perform(post("/courses/edit-course-description").param("id", id.toString())
                .param("description", newDescription)).andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));

        verify(service).updateDescription(id, newDescription);
    }

    @Test
    void addFacultyPanel_shouldReturnStatus200OkAndView_whenRequested() throws Exception {
        Long courseId = 1L;
        List<FacultyDto> courseFaculties = List.of(new FacultyDto(FacultyDto.builder().id(11L)));

        when(facultyService.facultiesNotOnRequestedCourse(courseId)).thenReturn(courseFaculties);
        mockMvc.perform(get("/courses/add-faculty-to-course-panel")
                .param("courseId", courseId.toString())).andExpect(status().isOk())
            .andExpect(model().attribute("faculties", courseFaculties))
            .andExpect(model().attribute("courseId", courseId))
            .andExpect(view().name("courses/addFaculties"));
    }

    @Test
    void shouldReturnStatus302Redirect_whenRequested() throws Exception {
        Long facultyId = 1L;
        Long courseId = 2L;
        mockMvc.perform(post("/courses/delete-faculty-from-course").with(csrf())
                .with(user("admin").roles("ADMIN")).param("facultyId", facultyId.toString())
                .param("courseId", courseId.toString()))
            .andExpect(status().is(302)).andExpect(redirectedUrl("/courses/course-details?courseId=2"));
    }

    @Test
    void shouldAddFacultyToCourseAndReturnStatus302Redirect_whenRequested() throws Exception {
        Long courseId = 1L;
        Long facultyId = 11L;

        mockMvc.perform(post("/courses/add-faculty-to-course").with(csrf()).param(
                "courseId", courseId.toString()).param("facultyId", facultyId.toString())
            .with(user("admin").roles("ADMIN"))).andExpect(status().is(302)).andExpect(
            redirectedUrl("/courses/course-details?courseId=1"));
    }
}
