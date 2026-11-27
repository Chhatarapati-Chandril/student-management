package com.example.ucs067.studentmanagement.controller;

import com.example.ucs067.studentmanagement.dto.CourseRequest;
import com.example.ucs067.studentmanagement.dto.CourseResponse;
import com.example.ucs067.studentmanagement.dto.StudentRequest;
import com.example.ucs067.studentmanagement.dto.StudentResponse;
import com.example.ucs067.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.createStudent(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Integer id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Integer id,
            @Valid @RequestBody StudentRequest request
    ) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search/name/{name}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<StudentResponse>> searchByName(@PathVariable String name) {
        return ResponseEntity.ok(studentService.searchByName(name));
    }

    @GetMapping("/search/name/contains/{keyword}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<StudentResponse>> searchByNameContaining(@PathVariable String keyword) {
        return ResponseEntity.ok(studentService.searchByNameContaining(keyword));
    }

    @GetMapping("/search/email/{email}")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<StudentResponse>> searchByEmail(@PathVariable String email) {
        return ResponseEntity.ok(studentService.searchByEmail(email));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<Page<StudentResponse>> getStudentsPage(Pageable pageable) {
        return ResponseEntity.ok(studentService.getStudentsPage(pageable));
    }

    @GetMapping("/sort/name")
    @PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
    public ResponseEntity<List<StudentResponse>> getStudentsSortedByName() {
        return ResponseEntity.ok(studentService.getStudentsSortedByName());
    }

    @PostMapping("/{studentId}/courses")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CourseResponse> enrollCourse(
            @PathVariable Integer studentId,
            @Valid @RequestBody CourseRequest request
    ) {
        CourseResponse created = studentService.enrollCourse(studentId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/courses/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
