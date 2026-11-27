package com.example.ucs067.studentmanagement.dto;

import java.time.Instant;
import java.util.List;

public record StudentResponse(
        Integer id,
        String name,
        String email,
        List<CourseResponse> courses,
        Instant createdAt,
        Instant updatedAt
) {
}
