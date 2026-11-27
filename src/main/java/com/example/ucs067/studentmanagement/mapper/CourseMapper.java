package com.example.ucs067.studentmanagement.mapper;

import com.example.ucs067.studentmanagement.dto.CourseRequest;
import com.example.ucs067.studentmanagement.dto.CourseResponse;
import com.example.ucs067.studentmanagement.entity.Course;
import com.example.ucs067.studentmanagement.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {

    public CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getCredits(),
                course.getStudent() != null ? course.getStudent().getId() : null,
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }

    public Course toEntity(CourseRequest request, Student student) {
        return new Course(request.title(), request.credits(), student);
    }
}
