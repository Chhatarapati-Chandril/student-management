package com.example.ucs067.studentmanagement.dto;

import java.time.Instant;

public record CourseResponse(
        Integer id,
        String title,
        Integer credits,
        Integer studentId,
        Instant createdAt,
        Instant updatedAt
) {
}
