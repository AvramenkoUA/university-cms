package com.ua.foxminded.universityscheduleproject.seed.seeder;


import com.ua.foxminded.universityscheduleproject.model.entity.*;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.AdminEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.StudentEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.TeacherEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.composition.UserEntity;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SeedRunner {


    private final FacultySeed facultySeed;
    private final UsersSeed userSeed;
    private final GroupSeed groupSeed;
    private final StudentSeed studentSeed;
    private final CourseSeed courseSeed;
    private final TeacherSeed teacherSeed;
    private final BuildingSeed buildingSeed;
    private final RoomsSeed roomsSeed;
    private final LessonsSeed lessonsSeed;
    private final AdminSeed adminSeed;
    private final EnrollmentSeed enrollmentSeed;


    public SeedRunner(FacultySeed facultySeed, UsersSeed userSeed, GroupSeed groupSeed, StudentSeed studentSeed,
                      CourseSeed courseSeed, TeacherSeed teacherSeed, BuildingSeed buildingSeed,
                      RoomsSeed roomsSeed, LessonsSeed lessonsSeed, AdminSeed adminSeed, EnrollmentSeed enrollmentSeed) {
        this.facultySeed = facultySeed;
        this.userSeed = userSeed;
        this.groupSeed = groupSeed;
        this.studentSeed = studentSeed;
        this.courseSeed = courseSeed;
        this.teacherSeed = teacherSeed;
        this.buildingSeed = buildingSeed;
        this.roomsSeed = roomsSeed;
        this.lessonsSeed = lessonsSeed;
        this.adminSeed = adminSeed;
        this.enrollmentSeed = enrollmentSeed;
    }

    public void seedAll(List<UserEntity> users, List<CourseEntity> courses, List<FacultyEntity> faculties, List<GroupEntity> groups,
                        List<StudentEntity> students, List<TeacherEntity> teachers, List<BuildingEntity> buildings,
                        List<RoomEntity> rooms, List<LessonEntity> lessons, List<AdminEntity> admins,
                        List<StudentCoursesEnrollmentEntity> enrollments) {

        userSeed.seed(users);
        courseSeed.seed(courses);
        facultySeed.seed(faculties);
        groupSeed.seed(groups);
        studentSeed.seed(students);
        teacherSeed.seed(teachers);
        buildingSeed.seed(buildings);
        roomsSeed.seed(rooms);
        lessonsSeed.seed(lessons);
        adminSeed.seed(admins);
        enrollmentSeed.seed(enrollments);
    }
}
