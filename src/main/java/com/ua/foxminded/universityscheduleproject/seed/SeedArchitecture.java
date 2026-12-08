package com.ua.foxminded.universityscheduleproject.seed;

import com.ua.foxminded.universityscheduleproject.model.entity.*;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import com.ua.foxminded.universityscheduleproject.seed.assigners.*;
import com.ua.foxminded.universityscheduleproject.seed.generator.*;
import com.ua.foxminded.universityscheduleproject.seed.seeder.SeedRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SeedArchitecture {

    private final CourseGenerator courseGenerator;
    private final FacultyGenerator facultyGenerator;
    private final GroupGenerator groupGenerator;
    private final UsersGenerator usersGenerator;
    private final GroupCourseAssigner groupCourseAssigner;
    private final StudentGroupAssigner studentGroupAssigner;
    private final TeacherCourseAssigner teacherCourseAssigner;
    private final FacultiesCoursesAssigner facultiesCoursesAssigner;
    private final AdminGenerator adminGenerator;
    private final BuildingGenerator buildingGenerator;
    private final RoomsGenerator roomsGenerator;
    private final LessonsGenerator lessonsGenerator;
    private final StudentsEnrollmentAssigner studentsEnrollmentAssigner;
    private final SeedRunner seedRunner;

    public SeedArchitecture(CourseGenerator courseGenerator, FacultyGenerator facultyGenerator,
                            GroupGenerator groupGenerator, UsersGenerator usersGenerator,
                            GroupCourseAssigner groupCourseAssigner, StudentGroupAssigner studentGroupAssigner,
                            TeacherCourseAssigner teacherCourseAssigner,
                            FacultiesCoursesAssigner facultiesCoursesAssigner, AdminGenerator adminGenerator,
                            BuildingGenerator buildingGenerator, RoomsGenerator roomsGenerator,
                            LessonsGenerator lessonsGenerator, StudentsEnrollmentAssigner studentsEnrollmentAssigner,
                            SeedRunner seedRunner) {

        this.courseGenerator = courseGenerator;
        this.facultyGenerator = facultyGenerator;
        this.groupGenerator = groupGenerator;
        this.usersGenerator = usersGenerator;
        this.groupCourseAssigner = groupCourseAssigner;
        this.studentGroupAssigner = studentGroupAssigner;
        this.teacherCourseAssigner = teacherCourseAssigner;
        this.facultiesCoursesAssigner = facultiesCoursesAssigner;
        this.adminGenerator = adminGenerator;
        this.buildingGenerator = buildingGenerator;
        this.roomsGenerator = roomsGenerator;
        this.lessonsGenerator = lessonsGenerator;
        this.studentsEnrollmentAssigner = studentsEnrollmentAssigner;
        this.seedRunner = seedRunner;
    }

    public void seed() {

        List<CourseEntity> courses = courseGenerator.generate();
        List<FacultyEntity> faculties = facultyGenerator.generate();
        List<GroupEntity> groups = groupGenerator.generate(faculties);
        List<UserEntity> users = usersGenerator.generate();
        List<AdminEntity> admins = adminGenerator.generate(users);
        List<BuildingEntity> buildings = buildingGenerator.generate();
        List<RoomEntity> rooms = roomsGenerator.generate(buildings);
        groupCourseAssigner.assign(groups, courses);
        List<TeacherEntity> teachers = teacherCourseAssigner.assignTeachers(users, courses);
        List<StudentEntity> students = studentGroupAssigner.assignStudents(users, groups, teachers);
        facultiesCoursesAssigner.assign(faculties, courses);
        List<LessonEntity> lessons = lessonsGenerator.generate(courses, rooms);
        List<StudentCoursesEnrollmentEntity> enrollments = studentsEnrollmentAssigner.assign(students);
        seedRunner.seedAll(users, courses, faculties, groups, students, teachers, buildings, rooms, lessons, admins,
            enrollments);
    }
}
