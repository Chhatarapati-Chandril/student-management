package com.example.ucs067.studentmanagement.mapper;

import com.example.ucs067.studentmanagement.dto.CourseResponse;
import com.example.ucs067.studentmanagement.dto.StudentRequest;
import com.example.ucs067.studentmanagement.dto.StudentResponse;
import com.example.ucs067.studentmanagement.entity.Student;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StudentMapper {

    private final CourseMapper courseMapper;

    public StudentMapper(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    public StudentResponse toResponse(Student student) {
        List<CourseResponse> courses = student.getCourses().stream()
                .map(courseMapper::toResponse)
                .toList();

        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                courses,
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }

    public Student toEntity(StudentRequest request) {
        return new Student(request.name(), request.email());
    }
}
