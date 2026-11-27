package com.example.ucs067.studentmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("dev")
class StudentManagementApplicationTests {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;
    private String studentToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = registerOrLogin("admin_test", "admin123", "ROLE_ADMIN");
        studentToken = registerOrLogin("student_test", "student123", "ROLE_STUDENT");
    }

    private String registerOrLogin(String username, String password, String role) throws Exception {
        String registerBody = """
                {"username":"%s","password":"%s","role":"%s"}
                """.formatted(username, password, role);

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andReturn();

        if (regResult.getResponse().getStatus() == 201) {
            JsonNode node = objectMapper.readTree(regResult.getResponse().getContentAsString());
            return node.get("token").asText();
        }

        String loginBody = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void studentRoleCannotCreateStudentReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Alice","email":"alice.rbac@example.com"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void invalidStudentReturns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Error"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void fullStudentAndCourseLifecycleWithSoftDelete() throws Exception {
        // 1. Create student
        MvcResult createResult = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"John Doe","email":"john.lifecycle@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andReturn();

        int studentId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asInt();

        // 2. Enroll course
        mockMvc.perform(post("/api/v1/students/{studentId}/courses", studentId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Algorithms","credits":4}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Algorithms"))
                .andExpect(jsonPath("$.studentId").value(studentId));

        // 3. Search & Pagination as ROLE_STUDENT
        mockMvc.perform(get("/api/v1/students/search/name/John Doe")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courses", hasSize(1)));

        mockMvc.perform(get("/api/v1/students/page?page=0&size=5")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        // 4. Soft delete
        mockMvc.perform(delete("/api/v1/students/{id}", studentId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 5. Subsequent GET returns 404
        mockMvc.perform(get("/api/v1/students/{id}", studentId)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }
}
