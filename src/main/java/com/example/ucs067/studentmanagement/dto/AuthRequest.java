package com.example.ucs067.studentmanagement.dto;

import com.example.ucs067.studentmanagement.entity.Role;
import jakarta.validation.constraints.NotBlank;

public record AuthRequest(
        @NotBlank(message = "Username is required")
        String username,

        @NotBlank(message = "Password is required")
        String password,

        Role role
) {
}
