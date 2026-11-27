package com.example.ucs067.studentmanagement.dto;

public record AuthResponse(
        String token,
        String username,
        String role
) {
}
