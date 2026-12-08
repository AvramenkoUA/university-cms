package com.ua.foxminded.universityscheduleproject.mapper;

import com.ua.foxminded.universityscheduleproject.model.dto.EnrollmentDto;
import com.ua.foxminded.universityscheduleproject.model.entity.enrollment.StudentCoursesEnrollmentEntity;
import org.springframework.stereotype.Component;

@Component
public class EnrollmentMapper {

    public EnrollmentDto map(StudentCoursesEnrollmentEntity entity) {
        return new EnrollmentDto.Builder().id(entity.getId()).studyStart(entity.getStartTime())
            .studyStatus(entity.getStudyStatus()).studyEnd(entity.getEndTime()).grade(entity.getGrade()).build();
    }
}
