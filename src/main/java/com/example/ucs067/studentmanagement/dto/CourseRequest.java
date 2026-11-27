package com.example.ucs067.studentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CourseRequest(
        @NotBlank(message = "Title is required")
        String title,

        @NotNull(message = "Credits are required")
        @Positive(message = "Credits must be positive")
        Integer credits
) {
}
