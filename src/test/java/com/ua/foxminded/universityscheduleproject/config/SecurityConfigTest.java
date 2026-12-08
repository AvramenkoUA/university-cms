package com.ua.foxminded.universityscheduleproject.config;

import com.ua.foxminded.universityscheduleproject.component.controllers.AdminController;
import com.ua.foxminded.universityscheduleproject.component.controllers.CourseController;
import com.ua.foxminded.universityscheduleproject.component.controllers.UserController;
import com.ua.foxminded.universityscheduleproject.model.dto.CourseDto;
import com.ua.foxminded.universityscheduleproject.service.AdminService;
import com.ua.foxminded.universityscheduleproject.service.CourseService;
import com.ua.foxminded.universityscheduleproject.service.FacultyService;
import com.ua.foxminded.universityscheduleproject.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({CourseController.class, UserController.class,
    AdminController.class})
@Import(SecurityConfig.class)
@EnableWebSecurity
public class SecurityConfigTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UserService userService;

    @MockitoBean
    AdminService adminService;

    @MockitoBean
    CourseService courseService;

    @MockitoBean
    FacultyService facultyService;

    @Test
    void shouldGiveAccessToGetAllUsers() throws Exception {
        mvc.perform(get("/users/all")
                .with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk());
    }

    @Test
    void shouldNotGiveAccessToGetAllUsers() throws Exception {
        mvc.perform(get("/users/all")
                .with(user("student").roles("STUDENT")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToAdminsAsStudent() throws Exception {
        mvc.perform(get("/admins").with(user("student").roles("STUDENT")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToAdminsAsTeacher() throws Exception {
        mvc.perform(get("/admins").with(user("teacher").roles("TEACHER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToUsersAsStudent() throws Exception {
        mvc.perform(get("/users").with(user("student").roles("STUDENT")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToUsersAsTeacher() throws Exception {
        mvc.perform(get("/users").with(user("teacher").roles("TEACHER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldRedirectToLoginForm() throws Exception {
        mvc.perform(get("/students/all")).andExpect(redirectedUrl("/login"));
    }

    @Test
    void shouldGetAccessToChangeRole_whenValidCSRFProvided() throws Exception {
        mvc.perform(post("/users/change-role").with(csrf())
                .with(user("admin").roles("ADMIN"))
                .param("userId", "1")
                .param("role", "ADMIN"))
            .andExpect(status().is(302));
    }

    @Test
    void shouldNotGetAccessToChangeRole_whenInvalidCSRFProvided() throws Exception {
        mvc.perform(post("/users/change-role")
                .with(user("admin")
                    .roles("ADMIN"))
                .param("userId", "1")
                .param("role", "ADMIN"))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldGiveAccessToAllCourses_whenRequestedAsAdmin() throws Exception {
        mvc.perform(get("/courses/all").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(view().name("courses/allCourses"));
    }

    @Test
    void shouldGetAccessToAllCourse_whenRequestedAsTeacher() throws Exception {
        mvc.perform(get("/courses/all").with(user("teacher").roles("TEACHER")))
            .andExpect(status().isOk()).andExpect(view().name("courses/allCourses"));
    }

    @Test
    void shouldGetAccessToAllCourses_whenRequestedAsStudent() throws Exception {
        mvc.perform(get("/courses/all").with(user("student").roles("STUDENT")))
            .andExpect(status().isOk()).andExpect(view().name("courses/allCourses"));
    }

    @Test
    void shouldGetAccessToCourseInfo_whenRequestedAsAdmin() throws Exception {

        CourseDto dto = CourseDto.builder().id(1L).build();
        when(courseService.findByIdWithFacultiesAndGroups(1L)).thenReturn(dto);
        mvc.perform(get("/courses/course-details").with(user("admin").roles("ADMIN"))
                .param("courseId", "1"))
            .andExpect(status().isOk()).andExpect(view().name("courses/viewDetails"));
    }

    @Test
    void shouldGetAccessToCoursesAddPanel_whenRequestAsAdmin() throws Exception {
        mvc.perform(get("/courses/add-course-panel").with(user("admin").roles("ADMIN")))
            .andExpect(status().isOk()).andExpect(view().name("courses/addCoursePanel"));
    }

    @Test
    void shouldNotGetAccessToAddCoursePanel_whenRequestedAsStudent() throws Exception {
        mvc.perform(get("/courses/add-course-panel").with(user("student").roles("STUDENT")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToAddCoursePanel_whenRequestedAsTeacher() throws Exception {
        mvc.perform(get("/courses/add-course-panel").with(user("teacher").roles("TEACHER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetAccessToCreateNewCourse_whenRequestedAsAdmin() throws Exception {
        mvc.perform(post("/courses/add-course").with(user("admin").roles("ADMIN"))
            .param("name", "Andrii").param("description", "Does Something")
            .with(csrf())).andExpect(status().is(302)).andExpect(redirectedUrl("/courses/all"));
    }

    @Test
    void shouldNotGetAccessToCreateNewCourse_whenRequestedAsStudent() throws Exception {
        mvc.perform(post("/courses/add-course").with(user("student").roles("STUDENT"))
                .with(csrf()).param("name", "Andrii").param("description", "Does Something"))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToCreateNewCourse_whenRequestedAsTeacher() throws Exception {
        mvc.perform(post("/courses/add-course").with(user("teacher").roles("TEACHER"))
                .with(csrf()).param("name", "Andrii").param("description", "Does Something"))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetAccessToDeleteCourse_whenRequestedAsAdmin() throws Exception {
        mvc.perform(post("/courses/course-delete").with(user("admin").roles("ADMIN"))
                .with(csrf()).param("id", "1")).andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));
    }

    @Test
    void shouldNotGetAccessToDeleteCourse_whenRequestedAsTeacher() throws Exception {
        mvc.perform(post("/courses/course-delete").with(user("teacher").roles("TEACHER"))
            .with(csrf()).param("id", "1")).andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToDeleteCourse_whenRequestedAsStudent() throws Exception {
        mvc.perform(post("/courses/course-delete").with(user("student").roles("STUDENT"))
            .with(csrf()).param("id", "1")).andExpect(status().isForbidden());
    }

    @Test
    void shouldGetAccessToEditCourseTable_whenRequestAsAdmin() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).build();
        when(courseService.findById(1L)).thenReturn(dto);
        mvc.perform(get("/courses/edit-course").with(user("admin").roles("ADMIN"))
                .param("id", "1"))
            .andExpect(status().isOk()).andExpect(view().name("courses/editCourse"));
    }

    @Test
    void shouldNotGetAccessToEditCourseTable_whenRequestAsStudent() throws Exception {

        mvc.perform(get("/courses/edit-course").with(user("student").roles("STUDENT")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToEditCourseTable_whenRequestAsTeacher() throws Exception {
        mvc.perform(get("/courses/edit-course").with(user("teacher").roles("TEACHER")))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetAccessToEditCourseName_whenRequestedAsAdmin() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).name("Andrii").build();
        when(courseService.updateName(1L, "Andrii")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-name").with(csrf()).with(user("admin").roles("ADMIN"))
                .param("id", "1").param("name", "Andrii")).andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));
    }

    @Test
    void shouldGetAccessToEditCourseDescription_whenRequestedAsAdmin() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).description("Does Something").build();
        when(courseService.updateDescription(1L, "Does Something")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-description").with(csrf()).with(user("admin").roles("ADMIN"))
                .param("id", "1").param("description", "Does Something"))
            .andExpect(status().is(302))
            .andExpect(redirectedUrl("/courses/all"));
    }

    @Test
    void shouldNotGetAccessToEditCourseName_whenRequestedAsStudent() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).name("Andrii").build();
        when(courseService.updateName(1L, "Andrii")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-name").with(csrf()).with(user("student").roles("STUDENT"))
            .param("id", "1").param("description", "Does Something")).andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToEditCourseDescription_whenRequestedAsStudent() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).description("Does Something").build();
        when(courseService.updateName(1L, "Does Something")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-description").with(csrf()).with(user("student").roles("STUDENT"))
            .param("id", "1").param("description", "Does Something")).andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToEditCourseName_whenRequestedAsTeacher() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).name("Andrii").build();
        when(courseService.updateName(1L, "Andrii")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-name").with(csrf()).with(user("teacher").roles("TEACHER"))
            .param("id", "1").param("description", "Does Something")).andExpect(status().isForbidden());
    }

    @Test
    void shouldNotGetAccessToEditCourseDescription_whenRequestedAsTeacher() throws Exception {
        CourseDto dto = CourseDto.builder().id(1L).description("Does Something").build();
        when(courseService.updateName(1L, "Does Something")).thenReturn(dto);
        mvc.perform(post("/courses/edit-course-description").with(csrf()).with(user("teacher").roles("TEACHER"))
            .param("id", "1").param("description", "Does Something")).andExpect(status().isForbidden());
    }
}

