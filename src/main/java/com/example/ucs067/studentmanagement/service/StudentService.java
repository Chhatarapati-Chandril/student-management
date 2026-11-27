package com.example.ucs067.studentmanagement.service;

import com.example.ucs067.studentmanagement.dto.CourseRequest;
import com.example.ucs067.studentmanagement.dto.CourseResponse;
import com.example.ucs067.studentmanagement.dto.StudentRequest;
import com.example.ucs067.studentmanagement.dto.StudentResponse;
import com.example.ucs067.studentmanagement.entity.Course;
import com.example.ucs067.studentmanagement.entity.Student;
import com.example.ucs067.studentmanagement.exception.DuplicateResourceException;
import com.example.ucs067.studentmanagement.exception.ResourceNotFoundException;
import com.example.ucs067.studentmanagement.mapper.CourseMapper;
import com.example.ucs067.studentmanagement.mapper.StudentMapper;
import com.example.ucs067.studentmanagement.repository.CourseRepository;
import com.example.ucs067.studentmanagement.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;
    private final CourseMapper courseMapper;

    public StudentService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            StudentMapper studentMapper,
            CourseMapper courseMapper
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentMapper = studentMapper;
        this.courseMapper = courseMapper;
    }

    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        if (studentRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Student with email '" + request.email() + "' already exists");
        }
        Student saved = studentRepository.save(studentMapper.toEntity(request));
        return studentMapper.toResponse(saved);
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    public StudentResponse getStudentById(Integer id) {
        return studentMapper.toResponse(findStudentOrThrow(id));
    }

    @Transactional
    public StudentResponse updateStudent(Integer id, StudentRequest request) {
        Student student = findStudentOrThrow(id);
        if (studentRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Student with email '" + request.email() + "' already exists");
        }
        student.setName(request.name());
        student.setEmail(request.email());
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Transactional
    public void deleteStudent(Integer id) {
        Student student = findStudentOrThrow(id);
        student.setDeleted(true);
        studentRepository.save(student);
    }

    public List<StudentResponse> searchByName(String name) {
        return studentRepository.findByName(name).stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    public List<StudentResponse> searchByNameContaining(String keyword) {
        return studentRepository.findByNameContaining(keyword).stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    public List<StudentResponse> searchByEmail(String email) {
        return studentRepository.findByEmail(email).stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    public Page<StudentResponse> getStudentsPage(Pageable pageable) {
        return studentRepository.findAll(pageable)
                .map(studentMapper::toResponse);
    }

    public List<StudentResponse> getStudentsSortedByName() {
        return studentRepository.findAll(Sort.by("name")).stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Transactional
    public CourseResponse enrollCourse(Integer studentId, CourseRequest request) {
        Student student = findStudentOrThrow(studentId);
        Course course = courseMapper.toEntity(request, student);
        Course saved = courseRepository.save(course);
        return courseMapper.toResponse(saved);
    }

    private Student findStudentOrThrow(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }
}
