package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Integer> {
    List<Course> findByStudentId(Integer studentId);
}
